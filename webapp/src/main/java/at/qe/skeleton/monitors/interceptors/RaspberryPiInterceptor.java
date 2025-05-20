package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.EntityLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Interceptor for RaspberryPi entity operations.
 * <p>
 * This Aspect intercepts save and delete operations on RaspberryPi entities
 * to perform logging, notification, and difference calculation.
 * </p>
 * Implements {@link Interceptor} for interception logic
 * and {@link Notifier} to create and manage notifications related to RaspberryPi.
 */
@Aspect
@Component
public class RaspberryPiInterceptor implements Interceptor, Notifier<RaspberryPi> {
    private final EntityInterceptor<RaspberryPi> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public RaspberryPiInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<RaspberryPi> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "RaspberryPi",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    /**
     * Intercepts the save operation of a RaspberryPi entity.
     * Delegates the interception to the underlying {@link EntityInterceptor}.
     *
     * @param joinPoint the join point representing the save operation
     * @return the result of the save operation
     * @throws Throwable if the intercepted method throws any
     */
    @Override
    @Around("execution(* at.qe.skeleton.services.RaspberryPiService.saveRaspberryPi(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    /**
     * Intercepts the delete operation of a RaspberryPi entity.
     * Delegates the interception to the underlying {@link EntityInterceptor}.
     *
     * @param joinPoint the join point representing the delete operation
     * @return the result of the delete operation
     * @throws Throwable if the intercepted method throws any
     */
    @Override
    @Around("execution(* at.qe.skeleton.services.RaspberryPiService.deleteRaspberryPi(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes a new notification for the given RaspberryPi entity.
     *
     * @param entity the RaspberryPi entity for which to create the notification
     * @return a new {@link EntityNotification} with appropriate title and inbox
     */
    @Override
    public EntityNotification initializeNotification(RaspberryPi entity) {
        return new EntityNotification(
                "RaspberryPi: %s",
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

    /**
     * Adds relevant inbox keys to the notification based on the RaspberryPi entity's network context.
     * If reload is true, reloads the entity fresh from the database to avoid stale data.
     *
     * @param notification the notification to add inbox keys to
     * @param entity       the RaspberryPi entity associated with the notification
     * @param reload       whether to reload the entity before processing
     */
    @Override
    public void addInboxKeys(EntityNotification notification, RaspberryPi entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (RaspberryPi) commonService.loadFresh(commonService::loadRaspberryPi, entity.getId());
        }
        Cluster cluster = entity.getCluster();
        if (cluster == null) {
            return;
        }
        Network network = cluster.getNetwork();
        if (network != null && network.getId() != null) {
            notification.getInboxKeys().add(network.getId());
        }
    }

    /**
     * Computes a detailed string representing the differences between the old and new
     * versions of the RaspberryPi entity.
     *
     * @param newRaspberryPi the updated RaspberryPi entity
     * @return a string describing the changes between old and new entity states
     */
    @Override
    public String getDiff(RaspberryPi newRaspberryPi) {
        entityManager.detach(newRaspberryPi);

        RaspberryPi oldRaspberryPi = (RaspberryPi) commonService.loadFresh(commonService::loadRaspberryPi, newRaspberryPi.getId());
        StringBuilder sb = new StringBuilder();

        Differ ipDiff = new ElementDiff<>("IP Address", oldRaspberryPi.getIpAddress(), newRaspberryPi.getIpAddress(), sb);
        ipDiff.appendDiff();

        Differ clusterDiff = new ElementDiff<>("Cluster", oldRaspberryPi.getCluster(), newRaspberryPi.getCluster(), sb);
        clusterDiff.appendDiff();

        Differ sensorStationDiff = new CollectionDiff<>("SensorStations", oldRaspberryPi.getSensorStations(), newRaspberryPi.getSensorStations(), sb);
        sensorStationDiff.appendDiff();

        return sb.toString();
    }
}
