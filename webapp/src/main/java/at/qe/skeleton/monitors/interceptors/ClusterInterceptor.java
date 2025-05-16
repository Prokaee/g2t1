package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.NotificationNotGeneratedException;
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
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Aspect
@Component
public class ClusterInterceptor implements Interceptor, Notifier<Cluster>, RaspberryPiNotifier {

    private final EntityInterceptor<Cluster> entityInterceptor;
    private final CommonService commonService;
    private final EntityNotificationService entityNotificationService;
    private final EntityLogger entityLogger;
    private final RaspberryPiUpdater raspberryPiUpdater;

    @Autowired
    public ClusterInterceptor(EntityNotificationService entityNotificationService,
                              EntityLogger<Cluster> logger, CommonService commonService, EntityLogger entityLogger, RaspberryPiUpdater raspberryPiUpdater) {
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Cluster",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
        this.entityNotificationService = entityNotificationService;
        this.entityLogger = entityLogger;
        this.raspberryPiUpdater = raspberryPiUpdater;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.saveCluster(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);

        Cluster cluster = (Cluster) joinPoint.getArgs()[0];
        notifyRaspberryPi(Set.of(cluster));
        return ret;
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deleteCluster(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);

        Cluster cluster = (Cluster) joinPoint.getArgs()[0];
        notifyRaspberryPi(Set.of(cluster));
        return ret;
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.mergeClusters(..)))")
    public Object interceptAroundMerge(ProceedingJoinPoint joinPoint) throws Throwable {
        Cluster cluster1 = commonService.loadCluster((Long) joinPoint.getArgs()[0]);
        Cluster cluster2 = commonService.loadCluster((Long) joinPoint.getArgs()[1]);

        if (cluster1 == null || cluster2 == null) {
            throw new IllegalArgumentException("Clusters cannot be null.");
        }

        EntityNotification entityNotification = initializeNotification(cluster1);

        entityNotification.setBody(cluster2 + " merged into " + cluster1);

        try {
            addInboxKeys(entityNotification, cluster1, true);
        } catch (Exception ignored) {}

        Cluster result = (Cluster) joinPoint.proceed();

        notifyRaspberryPi(Set.of(result));

        try {
            addInboxKeys(entityNotification, result, false);
        } catch (Exception ignored) {}

        Long id = result.getId();
        entityNotification.setEntityId(id);
        entityNotification.setSubject(entityNotification.getSubject().formatted(id));

        if (!entityNotification.getBody().isEmpty()) {
            try {
                entityNotificationService.save(entityNotification);
            } catch (Exception e) {
                throw new NotificationNotGeneratedException("Could not generate Message: " + entityNotification);
            }
        }

        entityLogger.logEvent(joinPoint, result, cluster2 + " merged into " + cluster1);
        return result;
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.splitCluster(..)))")
    public Object interceptAroundSplit(ProceedingJoinPoint joinPoint) throws Throwable {
        Cluster cluster1 = commonService.loadCluster((Long) joinPoint.getArgs()[0]);

        if (cluster1 == null) {
            throw new IllegalArgumentException("Clusters cannot be null.");
        }

        EntityNotification entityNotification = initializeNotification(cluster1);

        try {
            addInboxKeys(entityNotification, cluster1, true);
        } catch (Exception ignored) {}

        Cluster result = (Cluster) joinPoint.proceed();

        try {
            addInboxKeys(entityNotification, result, false);
        } catch (Exception ignored) {}

        Long id = result.getId();
        entityNotification.setBody(cluster1 + " was split up. New Cluster: " + result);
        entityNotification.setEntityId(id);
        entityNotification.setSubject(entityNotification.getSubject().formatted(id));

        if (!entityNotification.getBody().isEmpty()) {
            try {
                entityNotificationService.save(entityNotification);
            } catch (Exception e) {
                throw new NotificationNotGeneratedException("Could not generate Message: " + entityNotification);
            }
        }

        entityLogger.logEvent(joinPoint, result, "Cluster " + cluster1 + " was split up. New Cluster: " + result);

        return result;
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateEcoMode(..))")
    public Object interceptAroundActivateEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateNightMode(..))")
    public Object interceptAroundActivateNightMode(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateTimedPlayback(..))")
    public Object interceptAroundActivateTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateEcoMode(..))")
    public Object interceptAroundDeactivateEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateNightMode(..))")
    public Object interceptAroundDeactivateNightMode(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateTimedPlayback(..))")
    public Object interceptAroundDeactivateTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureEcoMode(..))")
    public Object interceptAroundConfigureEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureNightMode(..))")
    public Object interceptAroundConfigureNightMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureTimedPlayback(..))")
    public Object interceptAroundConfigureTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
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

    private Object loadClustersByIdAndNotify(ProceedingJoinPoint joinPoint) throws Throwable {
        Long id = (Long) joinPoint.getArgs()[0];
        Cluster cluster = (Cluster) commonService.loadFresh(commonService::loadCluster, id);
        Object res = joinPoint.proceed();
        notifyRaspberryPi(Set.of(cluster));
        try {
            raspberryPiUpdater.handleNotificationRequest(Set.of(cluster), "rooms");
        } catch (Exception ignored) {}
        return res;
    }

    @Override
    public void notifyRaspberryPi(Set<Cluster> clusters) {
        try {
            raspberryPiUpdater.handleNotificationRequest(clusters, "raspberry-pi");
        } catch (Exception ignored) {}
    }
}
