package at.qe.skeleton.monitors.interceptors;


import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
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
public class SensorStationInterceptor implements Interceptor, Notifier<SensorStation> {

    private final EntityInterceptor<SensorStation> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public SensorStationInterceptor(EntityNotificationService entityNotificationService,
                           CommonService commonService, EntityLogger<SensorStation> logger,
                           EntityManager entityManager) {
        this.entityManager = entityManager;
        Function<SensorStation, EntityNotification> notificationInitializer = this::initializeNotification;
        Function<SensorStation, String> diff = this::getDiff;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "SensorStation",
                notificationInitializer,
                diff,
                logger);
        this.commonService = commonService;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.saveSensorStation(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.deleteSensorStation(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(SensorStation entity) {
        return new EntityNotification(
                "SensorStation: %s",
                entity.getClass().getSimpleName(),
                Set.of(NotificationVisibility.NET_ADMIN, NotificationVisibility.SYS_ADMIN)
        );
    }

    @Override
    public String getDiff(SensorStation newSensorStation) {
        entityManager.detach(newSensorStation);

        SensorStation oldSensorStation = (SensorStation) commonService.loadFresh(commonService::loadSensorStation, newSensorStation.getId());
        StringBuilder sb = new StringBuilder();

        Differ<Room> roomDiff = new ElementDiff<>("Room", oldSensorStation.getRoom(), newSensorStation.getRoom(), sb);
        roomDiff.appendDiff();

        Differ<RaspberryPi> raspberryPiDiff = new ElementDiff<>("RaspberryPi", oldSensorStation.getRaspberryPi(), newSensorStation.getRaspberryPi(), sb);
        raspberryPiDiff.appendDiff();

        Differ<Speaker> speakerDiff = new CollectionDiff<>("Speakers", oldSensorStation.getSpeakers(), newSensorStation.getSpeakers(), sb);
        speakerDiff.appendDiff();

        return sb.toString();
    }
}
