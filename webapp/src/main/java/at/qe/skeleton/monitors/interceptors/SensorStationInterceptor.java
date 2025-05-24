package at.qe.skeleton.monitors.interceptors;


import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.EntityLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;


/**
 * Interceptor for {@link SensorStation} entity operations.
 * <p>
 * This aspect intercepts save and delete operations on {@link SensorStation}
 * objects to manage entity notifications, calculate differences between
 * entity states, and notify connected Raspberry Pi devices about relevant updates.
 * </p>
 * <p>
 * It delegates core interception logic to an {@link EntityInterceptor} specialized
 * for {@link SensorStation}, and implements notification and difference calculation
 * methods specific to SensorStation entities.
 * </p>
 *
 * @see SensorStation
 * @see EntityInterceptor
 * @see RaspberryPiUpdater
 */
@Aspect
@Component
public class SensorStationInterceptor implements Interceptor, Notifier<SensorStation> {

    private final EntityInterceptor<SensorStation> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;
    private final RaspberryPiUpdater raspberryPiUpdater;

    @Autowired
    public SensorStationInterceptor(EntityNotificationService entityNotificationService,
                                    CommonService commonService, EntityLogger<SensorStation> logger,
                                    EntityManager entityManager, RaspberryPiUpdater raspberryPiUpdater) {
        this.entityManager = entityManager;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "SensorStation",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
        this.raspberryPiUpdater = raspberryPiUpdater;
    }

    /**
     * Intercepts and processes save operations for SensorStation entities.
     * Delegates to the internal {@link EntityInterceptor} and triggers Raspberry Pi notifications.
     *
     * @param joinPoint the join point representing the save method call
     * @return the result of the save operation
     * @throws Throwable if the intercepted method throws any
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.saveSensorStation(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret =  entityInterceptor.interceptAroundSave(joinPoint);
        SensorStation sensorStation = (SensorStation) joinPoint.getArgs()[0];
        notifyRaspberryPi(sensorStation);
        return ret;
    }

    /**
     * Intercepts and processes delete operations for SensorStation entities.
     * Notifies Raspberry Pi before delegating to the internal {@link EntityInterceptor}.
     *
     * @param joinPoint the join point representing the delete method call
     * @return the result of the delete operation
     * @throws Throwable if the intercepted method throws any
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.deleteSensorStation(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        SensorStation sensorStation = (SensorStation) joinPoint.getArgs()[0];
        notifyRaspberryPi(sensorStation);

        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes a new {@link EntityNotification} for the given SensorStation entity.
     *
     * @param entity the SensorStation entity to create the notification for
     * @return a new EntityNotification instance
     */
    @Override
    public EntityNotification initializeNotification(SensorStation entity) {
        return new EntityNotification(
                "SensorStation: %s",
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

    /**
     * Adds relevant inbox keys to the notification based on the SensorStation's
     * associated Network entity. Reloads the entity if requested.
     *
     * @param notification the notification to enrich with inbox keys
     * @param entity       the SensorStation entity
     * @param reload       whether to reload the entity from the database
     */
    @Override
    public void addInboxKeys(EntityNotification notification, SensorStation entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (SensorStation) commonService.loadFresh(commonService::loadSensorStation, entity.getId());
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
     * Computes a textual difference between the old and new states of the given SensorStation.
     *
     * @param newSensorStation the new SensorStation state
     * @return a string describing the differences
     */
    @Override
    public String getDiff(SensorStation newSensorStation) {
        entityManager.detach(newSensorStation);

        SensorStation oldSensorStation = (SensorStation) commonService.loadFresh(commonService::loadSensorStation, newSensorStation.getId());
        StringBuilder sb = new StringBuilder();

        Differ roomDiff = new ElementDiff<>("Room", oldSensorStation.getRoom(), newSensorStation.getRoom(), sb);
        roomDiff.appendDiff();

        Differ raspberryPiDiff = new ElementDiff<>("RaspberryPi", oldSensorStation.getRaspberryPi(), newSensorStation.getRaspberryPi(), sb);
        raspberryPiDiff.appendDiff();

        Differ speakerDiff = new CollectionDiff<>("Speakers", oldSensorStation.getSpeakers(), newSensorStation.getSpeakers(), sb);
        speakerDiff.appendDiff();

        return sb.toString();
    }

    /**
     * Notifies the Raspberry Pi devices associated with the SensorStation's cluster.
     * If the cluster cannot be determined, the notification is skipped silently.
     *
     * @param sensorStation the SensorStation triggering the notification
     */
    public void notifyRaspberryPi(SensorStation sensorStation) {
        try {
            Cluster cluster = null;
            if(sensorStation != null && sensorStation.getRoom() != null) {
                entityManager.detach(sensorStation.getRoom().getCluster());
                cluster =(Cluster) commonService.loadFresh(commonService::loadCluster, sensorStation.getRoom().getCluster().getId());
            }
            if(cluster != null) {
                raspberryPiUpdater.handleNotificationRequest(Set.of(cluster), "rooms", commonService.getAuthenticatedUser().getId());
            }
        } catch (Exception ignored) {}
    }
}
