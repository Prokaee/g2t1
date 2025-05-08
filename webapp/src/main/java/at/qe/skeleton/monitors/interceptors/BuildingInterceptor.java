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
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Aspect
@Component
public class BuildingInterceptor implements Interceptor, Notifier<Building> {

    private final EntityInterceptor<Building> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public BuildingInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<Building> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Building",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.BuildingService.save(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.BuildingService.deleteBuilding(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Building entity) {
        return new EntityNotification(
                "Building: " + entity.getName(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    @Override
    public void addInboxKeys(EntityNotification notification, Building entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = commonService.loadBuilding(entity.getId());
        }
        notification.getInboxKeys().addAll(
                entity.getRooms().stream()
                        .map(Room::getCluster)
                        .filter(Objects::nonNull)
                        .map(Cluster::getNetwork)
                        .filter(Objects::nonNull)
                        .map(Network::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
    }

    @Override
    public String getDiff(Building newBuilding) {
        entityManager.flush();
        entityManager.clear();

        Building oldBuilding = (Building) commonService.loadFresh(commonService::loadBuilding, newBuilding.getId());
        StringBuilder sb = new StringBuilder();

        Differ<String> nameDiff = new ElementDiff<>("Name", oldBuilding.getName(), newBuilding.getName(), sb);
        nameDiff.appendDiff();

        Differ<Room> roomDiff = new CollectionDiff<>("Rooms", oldBuilding.getRooms(), newBuilding.getRooms(), sb);
        roomDiff.appendDiff();

        return sb.toString();
    }
}
