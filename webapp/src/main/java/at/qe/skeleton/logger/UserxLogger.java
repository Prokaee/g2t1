package at.qe.skeleton.logger;

import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.UserxService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

import java.util.Optional;

public class UserxLogger extends UpdateLogger {
    private final UserxService userxService;

    public UserxLogger(UserxService userxService) {
        this.userxService = userxService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        Optional<Userx> user = userxService.loadUser(persistable.getId());
        return user.map(userx -> javers.compare(userx, persistable)).orElse(null);
    }
}
