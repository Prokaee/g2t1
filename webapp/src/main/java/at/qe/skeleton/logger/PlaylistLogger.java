package at.qe.skeleton.logger;

import at.qe.skeleton.services.PlaylistService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class PlaylistLogger extends UpdateLogger {
    private final PlaylistService playlistService;

    public PlaylistLogger(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @Override
    public Diff getDiff(Persistable<Long> playlist) {
        return javers.compare(playlistService.loadPlaylist(playlist.getId()), playlist);
    }
}
