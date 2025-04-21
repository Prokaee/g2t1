package at.qe.skeleton.logger;

import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class SpeakerLogger extends UpdateLogger {
    private final CommonService commonService;

    public SpeakerLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(commonService.loadSpeaker(persistable.getId()), persistable);
    }
}
