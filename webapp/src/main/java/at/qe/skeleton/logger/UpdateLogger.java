package at.qe.skeleton.logger;

import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public abstract class UpdateLogger {
    final Javers javers = JaversBuilder.javers().build();

    public abstract Diff getDiff(Persistable<Long> persistable);
}
