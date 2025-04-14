package at.qe.skeleton.logger;

import at.qe.skeleton.services.NetworkService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class NetworkLogger extends UpdateLogger {
    private NetworkService networkService;

    public NetworkLogger(NetworkService networkService) {
        this.networkService = networkService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(networkService.loadNetwork(persistable.getId()), persistable);
    }
}
