package at.qe.skeleton.logger;

import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class ClusterLogger extends UpdateLogger {

    private final CommonService commonService;;

    public ClusterLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(commonService.loadCluster(persistable.getId()), persistable);
    }
}
