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

/**
 * Aspect-based interceptor for {@link Building} entities.
 * <p>
 * Monitors persistence operations (save and delete) to trigger:
 * <ul>
 *     <li>Entity change logging</li>
 *     <li>Notification creation</li>
 *     <li>Inbox key calculation for affected users</li>
 * </ul>
 * <p>
 * The interceptor compares entity state before and after the save operation
 * and logs meaningful diffs (name and room assignments).
 */
@Aspect
@Component
public class BuildingInterceptor implements Interceptor, Notifier<Building> {

    private final EntityInterceptor<Building> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    /**
     * Creates a new BuildingInterceptor with required services.
     *
     * @param entityNotificationService the service for sending entity notifications
     * @param commonService             utility service for entity loading
     * @param logger                    logger used to log entity changes
     * @param entityManager             JPA entity manager for detaching entities before diffing
     */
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

    /**
     * Aspect wrapper for the save operation on {@link at.qe.skeleton.services.BuildingService}.
     * Delegates to the generic {@link EntityInterceptor}.
     *
     * @param joinPoint the join point of the intercepted method
     * @return the result of the original save method
     * @throws Throwable if any error occurs during the interception or target method
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.BuildingService.save(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    /**
     * Aspect wrapper for the delete operation on {@link at.qe.skeleton.services.BuildingService}.
     * Delegates to the generic {@link EntityInterceptor}.
     *
     * @param joinPoint the join point of the intercepted method
     * @return the result of the original delete method
     * @throws Throwable if any error occurs during the interception or target method
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.BuildingService.deleteBuilding(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes a notification for a given {@link Building} entity.
     *
     * @param entity the building entity to notify about
     * @return a new {@link EntityNotification} for the building
     */
    @Override
    public EntityNotification initializeNotification(Building entity) {
        return new EntityNotification(
                "Building: " + entity.getName(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    /**
     * Adds inbox keys to a notification based on the building's room-network structure.
     *
     * @param notification the notification to enrich
     * @param entity       the building entity
     * @param reload       whether to reload the building entity from the database
     */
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

    /**
     * Computes a textual diff between the old and new state of a {@link Building}.
     *
     * @param newBuilding the updated building entity
     * @return a textual description of differences (name and rooms)
     */
    @Override
    public String getDiff(Building newBuilding) {
        entityManager.flush();
        entityManager.clear();

        Building oldBuilding = (Building) commonService.loadFresh(commonService::loadBuilding, newBuilding.getId());
        StringBuilder sb = new StringBuilder();

        Differ nameDiff = new ElementDiff<>("Name", oldBuilding.getName(), newBuilding.getName(), sb);
        nameDiff.appendDiff();

        Differ roomDiff = new CollectionDiff<>("Rooms", oldBuilding.getRooms(), newBuilding.getRooms(), sb);
        roomDiff.appendDiff();

        return sb.toString();
    }
}
