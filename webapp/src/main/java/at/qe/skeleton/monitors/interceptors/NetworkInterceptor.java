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

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.NetworkService.saveNetwork(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundSave(joinPoint);
    }

    @Override
    @Around(value = "execution(* at.qe.skeleton.services.NetworkService.deleteNetwork(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return entityInterceptor.interceptAroundDelete(joinPoint);
    }

    @Override
    public EntityNotification initializeNotification(Network network) {
        return new EntityNotification(
                "Network: " + network.getName(),
                network.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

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

    @Override
    public String getDiff(Network newNetwork) {
        StringBuilder sb = new StringBuilder();

        entityManager.detach(newNetwork);
        Network oldNetwork = (Network) commonService.loadFresh(commonService::loadNetwork, newNetwork.getId());

        Differ<String> nameDiff = new ElementDiff<>("Name", oldNetwork.getName(), newNetwork.getName(), sb);
        nameDiff.appendDiff();

        Differ<Userx> userDiff = new CollectionDiff<>("Users", oldNetwork.getUsers(), newNetwork.getUsers(), sb);
        userDiff.appendDiff();

        return sb.toString();
    }
}
