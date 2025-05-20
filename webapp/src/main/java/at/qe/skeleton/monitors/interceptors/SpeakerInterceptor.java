package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.*;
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

/**
 * Interceptor for Speaker entity operations to handle notifications and logging.
 * <p>
 * This class intercepts save and delete operations on {@link Speaker} entities and
 * manages the creation of notifications as well as the calculation of differences between
 * entity states for audit or notification purposes.
 * </p>
 * <p>
 * It implements the {@link Interceptor} interface for interception and the
 * {@link Notifier} interface to provide notification functionalities specific to {@link Speaker}.
 * </p>
 */
@Aspect
@Component
public class SpeakerInterceptor implements Interceptor, Notifier<Speaker> {
    private final EntityInterceptor<Speaker> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public SpeakerInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<Speaker> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Speaker",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    /**
     * Intercepts the execution of the saveSpeaker method in SpeakerService.
     * Delegates the interception logic to {@link EntityInterceptor#interceptAroundSave}.
     *
     * @param joinPoint the join point representing the saveSpeaker method call
     * @return the result of the intercepted method call
     * @throws Throwable if the intercepted method throws any exception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SpeakerService.saveSpeaker(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    /**
     * Intercepts the execution of the deleteSpeaker method in SpeakerService.
     * Delegates the interception logic to {@link EntityInterceptor#interceptAroundDelete}.
     *
     * @param joinPoint the join point representing the deleteSpeaker method call
     * @return the result of the intercepted method call
     * @throws Throwable if the intercepted method throws any exception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SpeakerService.deleteSpeaker(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes a new {@link EntityNotification} for the given Speaker entity.
     * The notification title uses the format "Speaker: %s".
     * The notification is assigned to the {@link Inbox#NETWORK_ADMINISTRATION} inbox.
     *
     * @param entity the Speaker entity for which the notification is created
     * @return the initialized {@link EntityNotification}
     */
    @Override
    public EntityNotification initializeNotification(Speaker entity) {
        return new EntityNotification(
                "Speaker: %s",
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

    /**
     * Adds inbox keys to the notification based on the network associated with the Speaker's Room.
     * <p>
     * If {@code reload} is true and the Speaker has a valid ID, the Speaker entity is reloaded fresh
     * from the database before processing.
     * </p>
     * <p>
     * The method extracts the {@link Network} ID from the Speaker's Room's Cluster and adds it to the
     * notification's inbox keys if available.
     * </p>
     *
     * @param notification the notification to add inbox keys to
     * @param entity       the Speaker entity related to the notification
     * @param reload       whether to reload the Speaker entity fresh from the database
     */
    @Override
    public void addInboxKeys(EntityNotification notification, Speaker entity, boolean reload) {
        if (entity == null) {
            return;
        }

        if (reload && entity.getId() != null) {
            entity = (Speaker) commonService.loadFresh(commonService::loadSpeaker, entity.getId());
        }
        Room room = entity.getRoom();
        if (room == null) {
            return;
        }

        Cluster cluster = room.getCluster();
        if (cluster == null) {
            return;
        }

        Network network = cluster.getNetwork();
        if (network != null && network.getId() != null) {
            notification.getInboxKeys().add(network.getId());
        }
    }

    /**
     * Computes a textual difference between the old and new Speaker entities.
     * <p>
     * This method detaches the new Speaker entity from the persistence context to avoid side effects,
     * loads the old Speaker entity fresh from the database, and then uses {@link ElementDiff}
     * to compare the "Room" and "SensorStation" properties.
     * The differences are appended to a StringBuilder and returned as a string.
     * </p>
     *
     * @param newSpeaker the updated Speaker entity
     * @return a string describing the differences between the old and new Speaker entities
     */
    @Override
    public String getDiff(Speaker newSpeaker) {
        entityManager.detach(newSpeaker);

        Speaker oldSpeaker = (Speaker) commonService.loadFresh(commonService::loadSpeaker, newSpeaker.getId());
        StringBuilder sb = new StringBuilder();

        Differ roomDiffer = new ElementDiff<>("Room", oldSpeaker.getRoom(), newSpeaker.getRoom(), sb);
        roomDiffer.appendDiff();

        Differ sensorStationDiffer = new ElementDiff<>("SensorStation", oldSpeaker.getSensorStation(), newSpeaker.getSensorStation(), sb);
        sensorStationDiffer.appendDiff();

        return sb.toString();
    }
}
