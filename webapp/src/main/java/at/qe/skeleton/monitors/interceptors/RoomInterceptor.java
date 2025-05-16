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

    @Override
    public EntityNotification initializeNotification(Room entity) {
        return new EntityNotification(
                "Room: " + entity.getName(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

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

    @Override
    public String getDiff(Room newRoom) {
        StringBuilder sb = new StringBuilder();
        entityManager.detach(newRoom);

        Room oldRoom = (Room) commonService.loadFresh(commonService::loadRoom, newRoom.getId());

        Differ<String> nameDiff = new ElementDiff<>("Name", oldRoom.getName(), newRoom.getName(), sb);
        nameDiff.appendDiff();

        Differ<Building> buildingDiff = new ElementDiff<>("Building", oldRoom.getBuilding(), newRoom.getBuilding(), sb);
        buildingDiff.appendDiff();

        Differ<Cluster> clusterDiffer = new ElementDiff<>("Cluster", oldRoom.getCluster(), newRoom.getCluster(), sb);
        clusterDiffer.appendDiff();

        Differ<Speaker> speakerDiffer = new CollectionDiff<>("Speakers", oldRoom.getSpeakers(), newRoom.getSpeakers(), sb);
        speakerDiffer.appendDiff();

        Differ<SensorStation> sensorStationDiffer = new CollectionDiff<>("SensorStations", oldRoom.getSensorStations(), newRoom.getSensorStations(), sb);
        sensorStationDiffer.appendDiff();

        return sb.toString();
    }

    @Override
    public void notifyRaspberryPi(Set<Cluster> cluster) {
        try {
            raspberryPiUpdater.handleNotificationRequest(cluster, "rooms");
        } catch (Exception ignored) {}
    }
}
