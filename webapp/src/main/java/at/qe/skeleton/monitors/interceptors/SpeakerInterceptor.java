package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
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
public class SpeakerInterceptor implements Interceptor, Notifier<Speaker> {
    private final EntityInterceptor<Speaker> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public SpeakerInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<Speaker> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        Function<Speaker, EntityNotification> notificationInitializer = this::initializeNotification;
        Function<Speaker, String> diff = this::getDiff;
        entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Speaker",
                notificationInitializer,
                diff,
                logger
        );
        this.commonService = commonService;
    }


    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SpeakerService.saveSpeaker(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SpeakerService.deleteSpeaker(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Speaker entity) {
        return new EntityNotification(
                "Speaker: %s",
                entity.getClass().getSimpleName(),
                Set.of(NotificationVisibility.SYS_ADMIN, NotificationVisibility.NET_ADMIN)
        );
    }

    @Override
    public String getDiff(Speaker newSpeaker) {
        entityManager.detach(newSpeaker);

        Speaker oldSpeaker = (Speaker) commonService.loadFresh(commonService::loadSpeaker, newSpeaker.getId());
        StringBuilder sb = new StringBuilder();

        Differ<Room> roomDiffer = new ElementDiff<>("Room", oldSpeaker.getRoom(), newSpeaker.getRoom(), sb);
        roomDiffer.appendDiff();

        Differ<SensorStation> sensorStationDiffer = new ElementDiff<>("SensorStation", oldSpeaker.getSensorStation(), newSpeaker.getSensorStation(), sb);
        sensorStationDiffer.appendDiff();

        return sb.toString();
    }
}
