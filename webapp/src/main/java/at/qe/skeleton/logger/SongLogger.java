package at.qe.skeleton.logger;


import at.qe.skeleton.services.SongService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class SongLogger extends UpdateLogger {
    private final SongService songService;

    public SongLogger(SongService songService) {
        this.songService = songService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(songService.loadSong(persistable.getId()), persistable);
    }
}
