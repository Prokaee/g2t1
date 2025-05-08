package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.EntityLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Aspect
@Component
public class PlaylistInterceptor implements Interceptor, Notifier<Playlist>, RaspberryPiNotifier {

    private final EntityInterceptor<Playlist> entityInterceptor;
    private final CommonService commonService;
    private final RaspberryPiUpdater raspberryPiUpdater;
    private final EntityManager entityManager;
    private final ClusterRepository clusterRepository;

    @Autowired
    public PlaylistInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, EntityLogger<Playlist> logger,
                               RaspberryPiUpdater raspberryPiUpdater, EntityManager entityManager, ClusterRepository clusterRepository) {
        this.raspberryPiUpdater = raspberryPiUpdater;
        this.entityManager = entityManager;
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Playlist",
                this::initializeNotification,
                this::addInboxKeys,
                this::getDiff,
                logger
        );
        this.commonService = commonService;
        this.clusterRepository = clusterRepository;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.savePlaylist(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);

        Playlist playlist = (Playlist) joinPoint.getArgs()[0];
        notifyRaspberryPi(findClusters(playlist));
        return ret;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.deletePlaylist(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);

        Playlist playlist = (Playlist) joinPoint.getArgs()[0];
        notifyRaspberryPi(findClusters(playlist));
        return ret;
    }

    @Override
    public EntityNotification initializeNotification(Playlist entity) {
        return new EntityNotification(
                "Playlist: " + entity.getTitle(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    @Override
    public void addInboxKeys(EntityNotification notification, Playlist entity, boolean reload) {
        if (entity == null || entity.getVisibility() == null) {
            return;
        }

        if (reload && entity.getId() != null) {
            entity = (Playlist) commonService.loadFresh(commonService::loadPlaylist, entity.getId());
        }

        switch (entity.getVisibility()) {
            case PUBLIC:
                notification.getInboxKeys().add(EntityNotification.MATCH_ANY_KEY);
                break;
            case INTERN:
                Userx creator;
                try {
                    creator = commonService.loadUser(entity.getCreatedBy().getId());
                } catch (Exception e) {
                    return;
                }

                if (creator == null) {
                    return;
                }

                notification.getInboxKeys().addAll(
                        creator.getNetworks().stream()
                            .map(Network::getId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet()));
                break;
            default:
                break;
        }
    }

    @Override
    public String getDiff(Playlist newPlaylist) {
        StringBuilder sb = new StringBuilder();
        entityManager.flush();
        entityManager.clear();

        Playlist oldPlaylist = (Playlist) commonService.loadFresh(commonService::loadPlaylist, newPlaylist.getId());

        Differ<String> titleDiff = new ElementDiff<>("Title", oldPlaylist.getTitle(), newPlaylist.getTitle(), sb);
        titleDiff.appendDiff();

        Differ<PlaylistVisibility> visibilityDiff = new ElementDiff<>("Visibility", oldPlaylist.getVisibility(), newPlaylist.getVisibility(), sb);
        visibilityDiff.appendDiff();

        Differ<Song> songDiff = new CollectionDiff<>("Song", oldPlaylist.getSongs(), newPlaylist.getSongs(), sb);
        songDiff.appendDiff();


        return sb.toString();
    }

    @Override
    public void notifyRaspberryPi(Set<Cluster> clusters) {
        try {
            raspberryPiUpdater.handleNotificationRequest(clusters, "playlist");
        } catch (Exception ignored) {}
    }

    private Set<Cluster> findClusters(Playlist playlist) {
        Set<Cluster> clustersWithPlaylist = new HashSet<>(clusterRepository.findAllByPlaylist1(playlist));
        clustersWithPlaylist.addAll(clusterRepository.findAllByPlaylist2(playlist));
        return clustersWithPlaylist;
    }
}
