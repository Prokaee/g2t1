package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Cluster;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClusterLogger implements Logger<Cluster> {
    private final LogService logService;

    @Autowired
    public ClusterLogger(LogService logService) {
        this.logService = logService;
    }

    @Override
    public void logCreate(JoinPoint joinPoint, Cluster loggable) {

    }

    @Override
    public void logUpdate(JoinPoint joinPoint, Cluster loggable) {

    }

    @Override
    public void logDelete(JoinPoint joinPoint, Cluster loggable) {

    }
}
