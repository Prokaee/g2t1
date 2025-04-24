package at.qe.skeleton.logger;

import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class NetworkLogger extends UpdateLogger {
    private CommonService commonService;

    public NetworkLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(commonService.loadNetwork(persistable.getId()), persistable);
    }
}
