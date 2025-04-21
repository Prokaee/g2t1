package at.qe.skeleton.logger;


import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class SongLogger extends UpdateLogger {
    private final CommonService commonService;

    public SongLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(commonService.loadSong(persistable.getId()), persistable);
    }
}
