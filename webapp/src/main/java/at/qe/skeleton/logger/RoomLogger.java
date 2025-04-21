package at.qe.skeleton.logger;

import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class RoomLogger extends UpdateLogger {
    private final CommonService commonService;

    public RoomLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(commonService.loadRoom(persistable.getId()), persistable);
    }
}
