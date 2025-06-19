package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.CouldNotDeleteEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.EntityLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.services.AccessControlOperation;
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

/**
 * Interceptor for {@link Playlist} entity operations that handles logging,
 * notification creation, and Raspberry Pi updates upon save or delete actions.
 * <p>
 * Implements {@link Interceptor} to intercept save and delete operations,
 * {@link Notifier} to create notifications about entity changes,
 * and {@link RaspberryPiNotifier} to notify external devices of updates.
 * </p>
 */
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

    /**
     * Intercepts the save operation of a playlist to handle logging, notifications,
     * and triggers Raspberry Pi updates for associated clusters.
     *
     * @param joinPoint the join point representing the intercepted save method call
     * @return the result of the original save operation
     * @throws Throwable if any error occurs during interception or the save operation
     */
    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.savePlaylist(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);

        Playlist playlist = (Playlist) joinPoint.getArgs()[0];
        notifyRaspberryPi(findClusters(playlist, AccessControlOperation.UPDATE));
        return ret;
    }

    /**
     * Intercepts the delete operation of a playlist to handle logging, notifications,
     * and triggers Raspberry Pi updates for associated clusters.
     *
     * @param joinPoint the join point representing the intercepted delete method call
     * @return the result of the original delete operation
     * @throws Throwable if any error occurs during interception or the delete operation
     */
    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.deletePlaylist(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Set<Cluster> clusters = findClusters((Playlist) joinPoint.getArgs()[0], AccessControlOperation.DELETE);
        clusters.forEach(entityManager::detach);
        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);

        notifyRaspberryPi(clusters);
        return ret;
    }

    /**
     * Initializes a notification for the given playlist entity.
     * The notification title includes the playlist's title, and the notification
     * is associated with the NETWORK inbox.
     *
     * @param entity the playlist entity
     * @return an initialized {@link EntityNotification}
     */
    @Override
    public EntityNotification initializeNotification(Playlist entity) {
        return new EntityNotification(
                "Playlist: " + entity.getTitle(),
                entity.getClass().getSimpleName(),
                Inbox.NETWORK
        );
    }

    /**
     * Adds inbox keys to the notification based on the playlist's visibility.
     * <ul>
     *     <li>If the playlist is PUBLIC, adds a wildcard key to notify all.</li>
     *     <li>If the playlist is INTERN, adds the IDs of the creator's networks.</li>
     *     <li>Optionally reloads the playlist entity if {@code reload} is true.</li>
     * </ul>
     *
     * @param notification the notification to update
     * @param entity       the playlist entity
     * @param reload       whether to reload the playlist before adding keys
     */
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

    /**
     * Computes and returns a textual diff describing changes between
     * the old and new versions of the playlist, including title, visibility,
     * and songs.
     *
     * @param newPlaylist the updated playlist entity
     * @return a string describing the differences found
     */
    @Override
    public String getDiff(Playlist newPlaylist) {
        StringBuilder sb = new StringBuilder();
        entityManager.flush();
        entityManager.clear();

        Playlist oldPlaylist = (Playlist) commonService.loadFresh(commonService::loadPlaylist, newPlaylist.getId());

        Differ titleDiff = new ElementDiff<>("Title", oldPlaylist.getTitle(), newPlaylist.getTitle(), sb);
        titleDiff.appendDiff();

        Differ visibilityDiff = new ElementDiff<>("Visibility", oldPlaylist.getVisibility(), newPlaylist.getVisibility(), sb);
        visibilityDiff.appendDiff();

        Differ songDiff = new CollectionDiff<>("Song", oldPlaylist.getSongs(), newPlaylist.getSongs(), sb);
        songDiff.appendDiff();


        return sb.toString();
    }

    /**
     * Notifies Raspberry Pi devices associated with the given clusters
     * about playlist changes by delegating to {@link RaspberryPiUpdater}.
     *
     * @param clusters the set of clusters to notify
     */
    @Override
    public void notifyRaspberryPi(Set<Cluster> clusters) {
        try {
            raspberryPiUpdater.handleNotificationRequest(clusters, "playlist", commonService.getAuthenticatedUser().getId());
        } catch (Exception ignored) {

        }
    }

    /**
     * Finds all clusters that reference the given playlist as either
     * playlist1 or playlist2.
     *
     * @param playlist the playlist to search for
     * @return a set of clusters associated with the playlist
     */
    private Set<Cluster> findClusters(Playlist playlist, AccessControlOperation operation) {
        if (playlist == null) {
            throw new IllegalArgumentException("playlist cannot be null");
        }
        if (playlist.getId() == null) {
            throw new IllegalArgumentException("playlist id cannot be null");
        }
        Set<Cluster> clustersWithPlaylist = new HashSet<>(clusterRepository.findAllByPlaylist1(playlist));
        if(operation == AccessControlOperation.DELETE && !clustersWithPlaylist.isEmpty()) {
            StringBuilder errors = new StringBuilder("Could not delete playlist " + playlist.getTitle() + " because it's referenced as Default-Playlist in the following Clusters: ");
            clustersWithPlaylist.forEach(cluster -> {
                errors.append(cluster.getName()).append(", ");
            });
            throw new CouldNotDeleteEntityException(errors.toString());
        }
        clustersWithPlaylist.addAll(clusterRepository.findAllByPlaylist2(playlist));
        return clustersWithPlaylist;
    }
}
