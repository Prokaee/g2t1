package at.qe.skeleton.logger;

import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class PlaylistLogger extends UpdateLogger {
    private final CommonService commonService;

    public PlaylistLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> playlist) {
        return javers.compare(commonService.loadPlaylist(playlist.getId()), playlist);
    }
}
