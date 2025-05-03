package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.EntityLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.NotificationVisibility;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Function;

@Aspect
@Component
public class RoomInterceptor implements Interceptor, Notifier<Room> {

    private final EntityInterceptor<Room> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public RoomInterceptor(EntityNotificationService entityNotificationService,
                           CommonService commonService, EntityLogger<Room> logger,
                           EntityManager entityManager) {
        this.entityManager = entityManager;
        Function<Room, EntityNotification> notificationInitializer = this::initializeNotification;
        Function<Room, String> diff = this::getDiff;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Room",
                notificationInitializer,
                diff,
                logger);
        this.commonService = commonService;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.RoomService.saveRoom(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }


    @Around("execution(* at.qe.skeleton.services.RoomService.deleteRoom(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Room entity) {
        return new EntityNotification(
                "Room: " + entity.getName(),
                entity.getClass().getSimpleName(),
                Set.of(NotificationVisibility.SYS_ADMIN, NotificationVisibility.NET_ADMIN, NotificationVisibility.NETWORK_WIDE)
        );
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
}
