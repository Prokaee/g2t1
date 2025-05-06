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

@Aspect
@Component
public class RaspberryPiInterceptor implements Interceptor, Notifier<RaspberryPi> {
    private final EntityInterceptor<RaspberryPi> entityInterceptor;
    private final CommonService commonService;
    private final EntityManager entityManager;

    @Autowired
    public RaspberryPiInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<RaspberryPi> logger,
                               EntityManager entityManager) {
        this.entityManager = entityManager;
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "RaspberryPi",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.RaspberryPiService.saveRaspberryPi(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.RaspberryPiService.deleteRaspberryPi(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(RaspberryPi entity) {
        return new EntityNotification(
                "RaspberryPi: %s",
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

    @Override
    public void addInboxKeys(EntityNotification notification, RaspberryPi entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (RaspberryPi) commonService.loadFresh(commonService::loadRaspberryPi, entity.getId());
        }
        Cluster cluster = entity.getCluster();
        if (cluster == null) {
            return;
        }
        Network network = cluster.getNetwork();
        if (network != null && network.getId() != null) {
            notification.getInboxKeys().add(network.getId());
        }
    }

    @Override
    public String getDiff(RaspberryPi newRaspberryPi) {
        entityManager.detach(newRaspberryPi);

        RaspberryPi oldRaspberryPi = (RaspberryPi) commonService.loadFresh(commonService::loadRaspberryPi, newRaspberryPi.getId());
        StringBuilder sb = new StringBuilder();

        Differ<String> ipDiff = new ElementDiff<>("IP Address", oldRaspberryPi.getIpAddress(), newRaspberryPi.getIpAddress(), sb);
        ipDiff.appendDiff();

        Differ<Cluster> clusterDiff = new ElementDiff<>("Cluster", oldRaspberryPi.getCluster(), newRaspberryPi.getCluster(), sb);
        clusterDiff.appendDiff();

        Differ<SensorStation> sensorStationDiff = new CollectionDiff<>("SensorStations", oldRaspberryPi.getSensorStations(), newRaspberryPi.getSensorStations(), sb);
        sensorStationDiff.appendDiff();

        return sb.toString();
    }
}
