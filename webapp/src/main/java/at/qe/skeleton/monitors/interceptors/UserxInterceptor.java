package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.diff.BooleanDiff;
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
import java.util.stream.Collectors;


/**
 * Interceptor class for Userx entities that handles monitoring and notification
 * related to user save and delete operations.
 *
 * <p>This class uses Aspect-Oriented Programming (AOP) to intercept calls to
 * {@code UserxService.saveUser(..)} and {@code UserxService.deleteUser(..)} and
 * delegates the logic to an internal {@link EntityInterceptor} instance.</p>
 *
 * <p>It also implements the {@link Notifier} interface to create and manage
 * notifications for changes on Userx entities.</p>
 *
 * <p>The class leverages {@link CommonService} for fresh entity loading, and
 * {@link EntityManager} for entity state management to detect and describe
 * differences between old and new entity states.</p>
 *
 * @see Interceptor
 * @see Notifier
 * @see EntityInterceptor
 * @see Userx
 */
@Aspect
@Component
public class UserxInterceptor implements Interceptor, Notifier<Userx> {

    private final CommonService commonService;
    private final EntityManager entityManager;
    private final EntityInterceptor<Userx> entityInterceptor;

    @Autowired
    public UserxInterceptor(CommonService commonService, EntityManager entityManager,
                            EntityNotificationService entityNotificationService,
                            EntityLogger<Userx> logger) {
        this.commonService = commonService;
        this.entityManager = entityManager;

        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "User",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
    }

    /**
     * Intercepts the save operation of a Userx entity.
     *
     * <p>This method is triggered around execution of
     * {@code UserxService.saveUser(..)} and delegates the interception
     * to the internal {@link EntityInterceptor}.</p>
     *
     * @param joinPoint the join point representing the method execution
     * @return the result of the save operation
     * @throws Throwable if any error occurs during the save interception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.UserxService.saveUser(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    /**
     * Intercepts the delete operation of an Userx entity.
     *
     * <p>This method is triggered around execution of
     * {@code UserxService.deleteUser(..)} and delegates the interception
     * to the internal {@link EntityInterceptor}.</p>
     *
     * @param joinPoint the join point representing the method execution
     * @return the result of the delete operation
     * @throws Throwable if any error occurs during the delete interception
     */
    @Override
    @Around(value = "execution(* at.qe.skeleton.services.UserxService.deleteUser(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    /**
     * Initializes a notification for a Userx entity.
     *
     * @param entity the Userx entity for which the notification is created
     * @return a new {@link EntityNotification} instance describing the user event
     */
    @Override
    public EntityNotification initializeNotification(Userx entity) {
        return new EntityNotification(
                "User: " + entity.getUsername(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

    /**
     * Adds inbox keys for the notification based on the networks the user belongs to.
     *
     * <p>If {@code reload} is true, it reloads the entity to get the most recent state.
     * Then it adds all network IDs associated with the user to the notification inbox keys.</p>
     *
     * @param notification the notification to update
     * @param entity the Userx entity
     * @param reload whether to reload the entity from the database
     */
    @Override
    public void addInboxKeys(EntityNotification notification, Userx entity, boolean reload) {
        if (entity == null) {
            return;
        }
        if (reload && entity.getId() != null) {
            entity = (Userx) commonService.loadFresh(commonService::loadUser, entity.getId());
        }
        notification.getInboxKeys().addAll(entity.getNetworks().stream()
                .map(Network::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));
    }

    /**
     * Computes the difference between the old and new states of a Userx entity.
     *
     * <p>Flushes and clears the entity manager to detach entities, then loads a fresh
     * instance of the old entity from the database. Uses various {@link Differ} implementations
     * to compare fields and collections, appending the differences to a string builder.</p>
     *
     * @param newUser the updated Userx entity
     * @return a string describing the differences between old and new entity states
     */
    @Override
    public String getDiff(Userx newUser) {
        entityManager.flush();
        entityManager.clear();

        Userx oldUser = (Userx) commonService.loadFresh(commonService::loadUser, newUser.getId());
        StringBuilder sb = new StringBuilder();

        Differ usernameDiff = new ElementDiff<>("Username", oldUser.getUsername(), newUser.getUsername(), sb);
        usernameDiff.appendDiff();

        Differ firstnameDiff = new ElementDiff<>("Firstname", oldUser.getFirstName(), newUser.getFirstName(), sb);
        firstnameDiff.appendDiff();

        Differ lastNameDiff = new ElementDiff<>("Lastname", oldUser.getLastName(), newUser.getLastName(), sb);
        lastNameDiff.appendDiff();

        Differ emailDiff = new ElementDiff<>("Email", oldUser.getEmail(), newUser.getEmail(), sb);
        emailDiff.appendDiff();

        Differ phoneDiff = new ElementDiff<>("Phone", oldUser.getPhone(), newUser.getPhone(), sb);
        phoneDiff.appendDiff();

        Differ userRoleDiff = new CollectionDiff<>("Roles", oldUser.getRoles(), newUser.getRoles(), sb);
        userRoleDiff.appendDiff();

        Differ networkDiff = new CollectionDiff<>("Networks", oldUser.getNetworks(), newUser.getNetworks(), sb);
        networkDiff.appendDiff();

        BooleanDiff enabledDiff = new BooleanDiff("Enabled", oldUser.isEnabled(), newUser.isEnabled(), sb);
        enabledDiff.appendDiff();

        return sb.toString();
    }
}
