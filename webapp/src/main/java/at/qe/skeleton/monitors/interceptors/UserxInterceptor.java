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

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.UserxService.saveUser(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.UserxService.deleteUser(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Userx entity) {
        return new EntityNotification(
                "User: " + entity.getUsername(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK_ADMINISTRATION
        );
    }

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

    @Override
    public String getDiff(Userx newUser) {
        //int ignored = newUser.getRoles().size();
        entityManager.flush();
        entityManager.clear();

        Userx oldUser = (Userx) commonService.loadFresh(commonService::loadUser, newUser.getId());
        StringBuilder sb = new StringBuilder();

        Differ<String> usernameDiff = new ElementDiff<>("Username", oldUser.getUsername(), newUser.getUsername(), sb);
        usernameDiff.appendDiff();

        Differ<String> firstnameDiff = new ElementDiff<>("Firstname", oldUser.getFirstName(), newUser.getFirstName(), sb);
        firstnameDiff.appendDiff();

        Differ<String> lastNameDiff = new ElementDiff<>("Lastname", oldUser.getLastName(), newUser.getLastName(), sb);
        lastNameDiff.appendDiff();

        Differ<String> emailDiff = new ElementDiff<>("Email", oldUser.getEmail(), newUser.getEmail(), sb);
        emailDiff.appendDiff();

        Differ<String> phoneDiff = new ElementDiff<>("Phone", oldUser.getPhone(), newUser.getPhone(), sb);
        phoneDiff.appendDiff();

        Differ<UserxRole> userRoleDiff = new CollectionDiff<>("Roles", oldUser.getRoles(), newUser.getRoles(), sb);
        userRoleDiff.appendDiff();

        Differ<Network> networkDiff = new CollectionDiff<>("Networks", oldUser.getNetworks(), newUser.getNetworks(), sb);
        networkDiff.appendDiff();

        BooleanDiff enabledDiff = new BooleanDiff("Enabled", oldUser.isEnabled(), newUser.isEnabled(), sb);
        enabledDiff.appendDiff();

        return sb.toString();
    }
}
