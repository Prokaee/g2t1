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

/**
 * Interceptor for all changes related to {@link Cluster} entities.
 * Handles logging, notification creation, and Raspberry Pi updates.
 */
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

    /**
     * Intercepts saving a cluster and notifies Raspberry Pis of the change.
     *
     * @param joinPoint The join point of the saveCluster method.
     * @return The result of the original saveCluster execution.
     * @throws Throwable if an error occurs during execution.
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.saveCluster(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);

        Cluster cluster = (Cluster) joinPoint.getArgs()[0];
        notifyRaspberryPi(Set.of(cluster));
        return ret;
    }

    /**
     * Intercepts deletion of a cluster and notifies Raspberry Pis of the removal.
     *
     * @param joinPoint The join point of the deleteCluster method.
     * @return The result of the original deleteCluster execution.
     * @throws Throwable if an error occurs during execution.
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deleteCluster(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);

        Cluster cluster = (Cluster) joinPoint.getArgs()[0];
        notifyRaspberryPi(Set.of(cluster));
        return ret;
    }

    /**
     * Intercepts merging of two clusters and triggers notification generation.
     *
     * @param joinPoint The join point of the mergeClusters method.
     * @return The result of the mergeClusters execution.
     * @throws Throwable if an error occurs during execution.
     */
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

    /**
     * Intercepts the execution of the splitCluster method in ClusterService to
     * perform additional processing around the split operation.
     * <p>
     * Loads the original cluster, initializes a notification, adds inbox keys before
     * and after the split, updates the notification body and subject, saves the notification,
     * and logs the event.
     *
     * @param joinPoint the join point representing the method execution
     * @return the new Cluster resulting from the split
     * @throws Throwable if the intercepted method or notification saving fails
     * @throws IllegalArgumentException if the cluster to split is null
     * @throws NotificationNotGeneratedException if saving the notification fails
     */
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

    /**
     * Intercepts the execution of {@code activateEcoMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode activation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode activation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateEcoMode(..))")
    public Object interceptAroundActivateEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }


    /**
     * Intercepts the execution of {@code activateNightMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode activation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode activation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateNightMode(..))")
    public Object interceptAroundActivateNightMode(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code activateTimedPlayback} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode activation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode activation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.activateTimedPlayback(..))")
    public Object interceptAroundActivateTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code deactivateEcoMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode deactivation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode deactivation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateEcoMode(..))")
    public Object interceptAroundDeactivateEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code deactivateNightMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode deactivation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode deactivation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateNightMode(..))")
    public Object interceptAroundDeactivateNightMode(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code deactivateTimedPlayback} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode deactivation,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode deactivation method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.deactivateTimedPlayback(..))")
    public Object interceptAroundDeactivateTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable{
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code configureEcoMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode configuration,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode configuration method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureEcoMode(..))")
    public Object interceptAroundConfigureEcoMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code configureNightMode} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode configuration,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode configuration method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureNightMode(..))")
    public Object interceptAroundConfigureNightMode(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Intercepts the execution of {@code configureTimedPlayback} method in {@link at.qe.skeleton.services.ClusterService}
     * and similar mode-related methods.
     * <p>
     * Loads the cluster by ID, proceeds with the mode configuration,
     * and triggers Raspberry Pi notifications.
     * </p>
     *
     * @param joinPoint The join point representing the mode configuration method.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the underlying method or notification process fails.
     */
    @Around(value = "execution(* at.qe.skeleton.services.ClusterService.configureTimedPlayback(..))")
    public Object interceptAroundConfigureTimedPlayback(ProceedingJoinPoint joinPoint) throws Throwable {
        return loadClustersByIdAndNotify(joinPoint);
    }

    /**
     * Initializes a new {@link EntityNotification} for the given {@link Cluster}.
     *
     * @param cluster The cluster for which to initialize the notification.
     * @return A new {@link EntityNotification} instance.
     */
    @Override
    public EntityNotification initializeNotification(Cluster cluster) {
        return new EntityNotification(
                "Cluster: " + cluster.getName(),
                cluster.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    /**
     * Adds inbox keys to the given notification based on the cluster's network.
     * <p>
     * Optionally reloads the cluster entity before adding keys.
     * </p>
     *
     * @param notification The notification to update.
     * @param entity       The cluster entity used to retrieve inbox keys.
     * @param reload       Whether to reload the cluster entity from the database.
     */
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

    /**
     * Compares the old and new states of a {@link Cluster} and returns a string
     * representation of the differences.
     *
     * @param newCluster The new cluster entity to compare.
     * @return A string describing the differences between the old and new cluster.
     */
    @Override
    public String getDiff(Cluster newCluster) {
        StringBuilder sb = new StringBuilder();

        Cluster oldCluster = (Cluster) commonService.loadFresh(commonService::loadCluster, newCluster.getId());

        Differ nameDiff = new ElementDiff<>("Name", oldCluster.getName(), newCluster.getName(), sb);
        nameDiff.appendDiff();

        Differ playlist1Diff = new ElementDiff<>("Playlist1", oldCluster.getPlaylist1(), newCluster.getPlaylist1(), sb);
        playlist1Diff.appendDiff();

        Differ playlist2Diff = new ElementDiff<>("Playlist2", oldCluster.getPlaylist2(), newCluster.getPlaylist2(), sb);
        playlist2Diff.appendDiff();

        Differ networkDiff = new ElementDiff<>("Network", oldCluster.getNetwork(), newCluster.getNetwork(), sb);
        networkDiff.appendDiff();

        Differ raspberryPiDiff = new CollectionDiff<>("RaspberryPis", oldCluster.getRaspberryPis(), newCluster.getRaspberryPis(), sb);
        raspberryPiDiff.appendDiff();

        Differ roomDiff = new CollectionDiff<>("Rooms", oldCluster.getRooms(), newCluster.getRooms(), sb);
        roomDiff.appendDiff();

        return sb.toString();
    }

    /**
     * Helper method to load clusters by ID, proceed with the intercepted method,
     * and notify Raspberry Pi devices about relevant updates.
     *
     * @param joinPoint The join point representing the intercepted method execution.
     * @return The result of the intercepted method execution.
     * @throws Throwable if the intercepted method throws an exception.
     */
    private Object loadClustersByIdAndNotify(ProceedingJoinPoint joinPoint) throws Throwable {
        Long id = (Long) joinPoint.getArgs()[0];
        Cluster cluster = (Cluster) commonService.loadFresh(commonService::loadCluster, id);
        Object res = joinPoint.proceed();
        try {
            raspberryPiUpdater.handleNotificationRequest(Set.of(cluster), "rooms", commonService.getAuthenticatedUser().getId());
        } catch (Exception ignored) {}
        return res;
    }

    /**
     * Notifies Raspberry Pi devices associated with the given set of clusters.
     *
     * @param clusters The set of clusters for which to notify Raspberry Pi devices.
     */
    @Override
    public void notifyRaspberryPi(Set<Cluster> clusters) {
        try {
            raspberryPiUpdater.handleNotificationRequest(clusters, "raspberry-pi", commonService.getAuthenticatedUser().getId());
        } catch (Exception ignored) {}
    }
}
