package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.monitors.diff.CollectionDiff;
import at.qe.skeleton.monitors.diff.Differ;
import at.qe.skeleton.monitors.diff.ElementDiff;
import at.qe.skeleton.monitors.logger.PlaylistLogger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.NotificationVisibility;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Function;

@Aspect
@Component
public class PlaylistInterceptor implements Interceptor, Notifier<Playlist> {

    private final EntityInterceptor<Playlist> entityInterceptor;
    private final CommonService commonService;
    private final RaspberryPiUpdater raspberryPiUpdater;
    private final EntityManager entityManager;

    @Autowired
    public PlaylistInterceptor(EntityNotificationService entityNotificationService,
                               CommonService commonService, PlaylistLogger playlistLogger,
                               RaspberryPiUpdater raspberryPiUpdater, EntityManager entityManager) {
        this.raspberryPiUpdater = raspberryPiUpdater;
        this.entityManager = entityManager;
        Function<Playlist, EntityNotification> notificationInitializer = this::initializeNotification;
        Function<Playlist, String> diff = this::getDiff;
        this.entityInterceptor = new EntityInterceptor<>(
                entityNotificationService,
                "Playlist",
                notificationInitializer,
                diff,
                playlistLogger
        );
        this.commonService = commonService;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.savePlaylist(..))")
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundSave(joinPoint);
        raspberryPiUpdater.notifyPlaylistUpdate(joinPoint);
        return ret;
    }

    @Override
    @Around("execution(* at.qe.skeleton.services.PlaylistService.deletePlaylist(..))")
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object ret = entityInterceptor.interceptAroundDelete(joinPoint);
        raspberryPiUpdater.notifyPlaylistUpdate(joinPoint);
        return ret;
    }

    @Override
    public EntityNotification initializeNotification(Playlist entity) {
        return new EntityNotification(
                "Playlist: " + entity.getTitle(),
                entity.getClass().getSimpleName(),
                Set.of(NotificationVisibility.SYS_ADMIN, NotificationVisibility.PLAYLIST_VISIBILITY)
        );
    }

    @Override
    public String getDiff(Playlist newPlaylist) {
        StringBuilder sb = new StringBuilder();
        entityManager.detach(newPlaylist);

        Playlist oldPlaylist = (Playlist) commonService.loadFresh(commonService::loadPlaylist, newPlaylist.getId());

        Differ<String> titleDiff = new ElementDiff<>("Title", oldPlaylist.getTitle(), newPlaylist.getTitle(), sb);
        titleDiff.appendDiff();

        Differ<Song> songDiff = new CollectionDiff<>("Song", oldPlaylist.getSongs(), newPlaylist.getSongs(), sb);
        songDiff.appendDiff();

        return sb.toString();
    }
}
