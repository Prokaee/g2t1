package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Persistable;
import org.springframework.stereotype.Service;

@Service
public class EntityLogger <T extends Loggable & Persistable<Long>> implements Logger<T> {

    private final LogService logService;

    @Autowired
    public EntityLogger(LogService logService) {
        this.logService = logService;
    }

    @Override
    public void logCreate(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.CREATED);
    }

    @Override
    public void logUpdate(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.UPDATED);
    }

    @Override
    public void logDelete(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.DELETED);
    }

    @Override
    public void logEvent(JoinPoint joinPoint, Loggable loggable, LogEventType eventType) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, eventType, loggable);
        logService.info(logEvent.toString());
    }

    public void logEvent(JoinPoint joinPoint, Loggable loggable, String message) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, message, loggable);
        logService.info(logEvent.toString());
    }
}
