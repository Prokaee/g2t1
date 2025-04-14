package at.qe.skeleton.logger;

import at.qe.skeleton.services.ClusterService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class ClusterLogger extends UpdateLogger {

    private final ClusterService clusterService;

    public ClusterLogger(ClusterService clusterService) {
        this.clusterService = clusterService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(clusterService.loadCluster(persistable.getId()), persistable);
    }
}
