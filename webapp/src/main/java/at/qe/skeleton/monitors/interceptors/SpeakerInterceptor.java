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
                Inbox.NETWORK_ADMINISTRATION
        );
    }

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
