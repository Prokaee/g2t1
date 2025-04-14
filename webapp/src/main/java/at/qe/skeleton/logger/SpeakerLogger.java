package at.qe.skeleton.logger;

import at.qe.skeleton.services.SpeakerService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class SpeakerLogger extends UpdateLogger {
    private final SpeakerService speakerService;

    public SpeakerLogger(SpeakerService speakerService) {
        this.speakerService = speakerService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(speakerService.loadSpeaker(persistable.getId()), persistable);
    }
}
