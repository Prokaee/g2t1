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
 * Interceptor aspect for {@link Room} entity operations.
 * <p>
 * This class intercepts save and delete operations on Room entities,
 * providing change notification, difference detection, and triggering
 * RaspberryPi updates related to the Room's Cluster.
 * </p>
 * <p>
 * Implements {@link Interceptor} for generic interception behavior,
 * {@link Notifier} to notify changes related to Room,
 * and {@link RaspberryPiNotifier} to notify related RaspberryPi clusters.
 * </p>
 */
@Aspect
@Component
public class RoomInterceptor implements Interceptor, Notifier<Room>, RaspberryPiNotifier {

    private final EntityInterceptor<Room> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;
    private final RaspberryPiUpdater raspberryPiUpdater;

    @Autowired
    public RoomInterceptor(EntityNotificationService entityNotificationService,
                           CommonService commonService, EntityLogger<Room> logger,
                           EntityManager entityManager, RaspberryPiUpdater raspberryPiUpdater) {
        this.entityManager = entityManager;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Room",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
        this.raspberryPiUpdater = raspberryPiUpdater;
    }

    /**
     * Intercepts Room save operations to add notification and RaspberryPi update behavior.
     *
     * @param joinPoint the join point of the intercepted save method call
     * @return the result of the save method execution
     * @throws Throwable if the intercepted method throws any exception
     */
    @Override
    @Around("execution(* at.qe.skeleton.services.RoomService.saveRoom(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);

        Room room = (Room) joinPoint.getArgs()[0];
        Cluster cluster = room != null ? room.getCluster() : null;
        if (cluster != null) {
            notifyRaspberryPi(Set.of(cluster));
        }
        return ret;
    }

    /**
     * Intercepts Room delete operations to add notification and RaspberryPi update behavior.
     *
     * @param joinPoint the join point of the intercepted delete method call
     * @return the result of the delete method execution
     * @throws Throwable if the intercepted method throws any exception
     */
    @Around("execution(* at.qe.skeleton.services.RoomService.deleteRoom(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {

        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);

        Room room = (Room) joinPoint.getArgs()[0];
        Cluster cluster = null;
        if(room != null && room.getCluster() != null) {
            entityManager.detach(room.getCluster());
            cluster = (Cluster) commonService.loadFresh(commonService::loadCluster, room.getCluster().getId());
        }
        if (cluster != null) {
            notifyRaspberryPi(Set.of(cluster));
        }
        return ret;
    }

    /**
     * Initializes an {@link EntityNotification} for the given Room entity.
     *
     * @param entity the Room entity for which to create a notification
     * @return a new EntityNotification with basic info for the Room
     */
    @Override
    public EntityNotification initializeNotification(Room entity) {
        return new EntityNotification(
                "Room: " + entity.getName(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    /**
     * Adds inbox keys to the given notification based on the Room's cluster network.
     *
     * @param notification the notification to enrich with inbox keys
     * @param entity       the Room entity related to the notification
     * @param reload       whether to reload the entity fresh before reading keys
     */
    @Override
    public void addInboxKeys(EntityNotification notification, Room entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (Room) commonService.loadFresh(commonService::loadRoom, entity.getId());
        }
        Cluster cluster = entity.getCluster();
        if (cluster == null) {
            return;
        }
        Network network = cluster.getNetwork();
        if (network != null && network.getId() != null) {
            notification.getInboxKeys().add(cluster.getNetwork().getId());
        }
    }

    /**
     * Computes the textual difference between the previous and new states of a Room entity.
     *
     * @param newRoom the updated Room entity
     * @return a string describing the differences between the old and new entity states
     */
    @Override
    public String getDiff(Room newRoom) {
        StringBuilder sb = new StringBuilder();
        entityManager.detach(newRoom);

        Room oldRoom = (Room) commonService.loadFresh(commonService::loadRoom, newRoom.getId());

        Differ nameDiff = new ElementDiff<>("Name", oldRoom.getName(), newRoom.getName(), sb);
        nameDiff.appendDiff();

        Differ buildingDiff = new ElementDiff<>("Building", oldRoom.getBuilding(), newRoom.getBuilding(), sb);
        buildingDiff.appendDiff();

        Differ clusterDiffer = new ElementDiff<>("Cluster", oldRoom.getCluster(), newRoom.getCluster(), sb);
        clusterDiffer.appendDiff();

        Differ speakerDiffer = new CollectionDiff<>("Speakers", oldRoom.getSpeakers(), newRoom.getSpeakers(), sb);
        speakerDiffer.appendDiff();

        Differ sensorStationDiffer = new CollectionDiff<>("SensorStations", oldRoom.getSensorStations(), newRoom.getSensorStations(), sb);
        sensorStationDiffer.appendDiff();

        return sb.toString();
    }

    /**
     * Notifies RaspberryPi systems about changes in the given set of Clusters.
     *
     * @param clusters the set of Cluster entities to notify RaspberryPi about
     */
    @Override
    public void notifyRaspberryPi(Set<Cluster> clusters) {
        try {
            raspberryPiUpdater.handleNotificationRequest(clusters, "rooms", commonService.getAuthenticatedUser().getId());
        } catch (Exception ignored) {}
    }
}
