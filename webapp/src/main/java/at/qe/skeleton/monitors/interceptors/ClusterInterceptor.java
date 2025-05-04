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
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ClusterInterceptor implements Interceptor, Notifier<Cluster> {

    private final EntityInterceptor<Cluster> entityInterceptor;
    private final CommonService commonService;

    @Autowired
    public ClusterInterceptor(EntityNotificationService entityNotificationService,
                              EntityLogger<Cluster> logger, CommonService commonService) {
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Cluster",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.saveCluster(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deleteCluster(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Cluster cluster) {
        return new EntityNotification(
                "Cluster: " + cluster.getName(),
                cluster.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    @Override
    public void addInboxKeys(EntityNotification notification, Cluster entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (Cluster) commonService.loadFresh(commonService::loadCluster, entity.getId());
        }
        Network network = entity.getNetwork();
        if (network != null && network.getId() != null) {
            notification.getInboxKeys().add(network.getId());
        }
    }

    @Override
    public String getDiff(Cluster newCluster) {
        StringBuilder sb = new StringBuilder();

        Cluster oldCluster = (Cluster) commonService.loadFresh(commonService::loadCluster, newCluster.getId());

        Differ<String> nameDiff = new ElementDiff<>("Name", oldCluster.getName(), newCluster.getName(), sb);
        nameDiff.appendDiff();

        Differ<Playlist> playlist1Diff = new ElementDiff<>("Playlist1", oldCluster.getPlaylist1(), newCluster.getPlaylist1(), sb);
        playlist1Diff.appendDiff();

        Differ<Playlist> playlist2Diff = new ElementDiff<>("Playlist2", oldCluster.getPlaylist2(), newCluster.getPlaylist2(), sb);
        playlist2Diff.appendDiff();

        Differ<Network> networkDiff = new ElementDiff<>("Network", oldCluster.getNetwork(), newCluster.getNetwork(), sb);
        networkDiff.appendDiff();

        Differ<RaspberryPi> raspberryPiDiff = new CollectionDiff<>("RaspberryPis", oldCluster.getRaspberryPis(), newCluster.getRaspberryPis(), sb);
        raspberryPiDiff.appendDiff();

        Differ<Room> roomDiff = new CollectionDiff<>("Rooms", oldCluster.getRooms(), newCluster.getRooms(), sb);
        roomDiff.appendDiff();

        return sb.toString();
    }
}
