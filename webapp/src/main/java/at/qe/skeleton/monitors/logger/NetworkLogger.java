package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Network;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NetworkLogger implements Logger<Network> {

    private final LogService logService;

    @Autowired
    public NetworkLogger(LogService logService) {
        this.logService = logService;
    }

    @Override
    public void logCreate(JoinPoint joinPoint, Network network) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.CREATED, network);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logUpdate(JoinPoint joinPoint, Network network) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.UPDATED, network);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logDelete(JoinPoint joinPoint, Network network) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.DELETED, network);
        logService.info(logEvent.getMessage());
    }
}
