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

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.saveSensorStation(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret =  entityInterceptor.interceptAroundSave(joinPoint);
        SensorStation sensorStation = (SensorStation) joinPoint.getArgs()[0];
        notifyRaspberryPi(sensorStation);
        return ret;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.SensorStationService.deleteSensorStation(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        SensorStation sensorStation = (SensorStation) joinPoint.getArgs()[0];
        notifyRaspberryPi(sensorStation);

        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(SensorStation entity) {
        return new EntityNotification(
                "SensorStation: %s",
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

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


    public void notifyRaspberryPi(SensorStation sensorStation) {
        try {
            Cluster cluster = null;
            if(sensorStation != null && sensorStation.getRoom() != null) {
                entityManager.detach(sensorStation.getRoom().getCluster());
                cluster =(Cluster) commonService.loadFresh(commonService::loadCluster, sensorStation.getRoom().getCluster().getId());
            }
            if(cluster != null) {
                raspberryPiUpdater.handleNotificationRequest(Set.of(cluster), "rooms");
            }
        } catch (Exception ignored) {}
    }
}
