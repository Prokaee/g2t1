package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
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

/**
 * Interceptor for the {@link Network} entity that handles notification
 * creation and logging around save and delete operations.
 * <p>
 * Delegates core interception logic to an {@link EntityInterceptor} specialized
 * for {@link Network}. Implements {@link Notifier} interface for custom notification
 * initialization, inbox key addition, and diff calculation.
 * </p>
 */
@Aspect
@Component
public class NetworkInterceptor implements Interceptor, Notifier<Network> {

    private final CommonService commonService;
    private final EntityInterceptor<Network> entityInterceptor;
    private final EntityManager entityManager;

    @Autowired
    public NetworkInterceptor(EntityNotificationService entityNotificationService,
                              CommonService commonService, EntityLogger<Network> logger,
                              EntityManager entityManager) {
        this.entityManager = entityManager;
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Network",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
    }

    /**
     * Intercepts the save operation of a {@link Network} entity.
     * Delegates to the internal {@link EntityInterceptor}.
     *
     * @param joinPoint the join point representing the save method execution
     * @return the result of the save operation
     * @throws Throwable if the save operation throws an exception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.NetworkService.saveNetwork(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    /**
     * Intercepts the delete operation of a {@link Network} entity.
     * Delegates to the internal {@link EntityInterceptor}.
     *
     * @param joinPoint the join point representing the delete method execution
     * @return the result of the delete operation
     * @throws Throwable if the delete operation throws an exception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.NetworkService.deleteNetwork(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes an {@link EntityNotification} for the given {@link Network}.
     *
     * @param network the network entity for which the notification is initialized
     * @return a new notification with subject and inbox set
     */
    @Override
    public EntityNotification initializeNotification(Network network) {
        return new EntityNotification(
                "Network: " + network.getName(),
                network.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    /**
     * Adds inbox keys to the given {@link EntityNotification} based on the
     * provided {@link Network} entity.
     * <p>
     * If {@code reload} is true and the network has an ID, reloads a fresh
     * instance of the network before adding keys.
     * </p>
     *
     * @param entityNotification the notification to which keys are added
     * @param entity             the network entity to extract keys from
     * @param reload             whether to reload the entity from the database
     */
    @Override
    public void addInboxKeys(EntityNotification entityNotification, Network entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (Network) commonService.loadFresh(commonService::loadNetwork, entity.getId());
        }
        if (entity.getId() != null) {
            entityNotification.getInboxKeys().add(entity.getId());
        }
    }

    /**
     * Computes a textual diff between the old and new state of a {@link Network}.
     * <p>
     * The diff includes changes in the network's name and its user collection.
     * </p>
     *
     * @param newNetwork the updated network entity
     * @return a string describing the changes between old and new network states
     */
    @Override
    public String getDiff(Network newNetwork) {
        StringBuilder sb = new StringBuilder();

        entityManager.detach(newNetwork);
        Network oldNetwork = (Network) commonService.loadFresh(commonService::loadNetwork, newNetwork.getId());

        Differ nameDiff = new ElementDiff<>("Name", oldNetwork.getName(), newNetwork.getName(), sb);
        nameDiff.appendDiff();

        Differ userDiff = new CollectionDiff<>("Users", oldNetwork.getUsers(), newNetwork.getUsers(), sb);
        userDiff.appendDiff();

        return sb.toString();
    }
}
