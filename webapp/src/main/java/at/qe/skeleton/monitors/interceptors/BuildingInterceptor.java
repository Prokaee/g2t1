package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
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
public class BuildingInterceptor implements Interceptor, Notifier<Building> {

    private final EntityInterceptor<Building> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public BuildingInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<Building> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        Function<Building, EntityNotification> notificationInitializer = this::initializeNotification;
        Function<Building, String> diff = this::getDiff;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Building",
                notificationInitializer,
                diff,
                logger);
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
                Set.of(NotificationVisibility.SYS_ADMIN)
        );
    }

    @Override
    public String getDiff(Building newBuilding) {
        entityManager.detach(newBuilding);

        Building oldBuilding = (Building) commonService.loadFresh(commonService::loadBuilding, newBuilding.getId());
        StringBuilder sb = new StringBuilder();

        Differ<String> nameDiff = new ElementDiff<>("Name", oldBuilding.getName(), newBuilding.getName(), sb);
        nameDiff.appendDiff();

        Differ<Room> roomDiff = new CollectionDiff<>("Rooms", oldBuilding.getRooms(), newBuilding.getRooms(), sb);
        roomDiff.appendDiff();

        return sb.toString();
    }
}
