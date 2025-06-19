package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Persistable;
import org.springframework.stereotype.Service;


/**
 * Service for logging entity lifecycle events such as creation, update, and deletion.
 *
 * @param <T> The type of entity to be logged. Must implement both {@link Loggable} and
 *            {@link org.springframework.data.domain.Persistable} with Long ID.
 */
@Service
public class EntityLogger <T extends Loggable & Persistable<Long>> implements Logger<T> {

    private final LogService logService;

    @Autowired
    public EntityLogger(LogService logService) {
        this.logService = logService;
    }

    /**
     * Logs a creation event for the given entity.
     *
     * @param joinPoint the join point of the intercepted method call
     * @param loggable  the entity that was created
     */
    @Override
    public void logCreate(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.CREATED);
    }

    /**
     * Logs an update event for the given entity.
     *
     * @param joinPoint the join point of the intercepted method call
     * @param loggable  the entity that was updated
     */
    @Override
    public void logUpdate(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.UPDATED);
    }

    /**
     * Logs a deletion event for the given entity.
     *
     * @param joinPoint the join point of the intercepted method call
     * @param loggable  the entity that was deleted
     */
    @Override
    public void logDelete(JoinPoint joinPoint, Loggable loggable) {
        logEvent(joinPoint, loggable, LogEventType.DELETED);
    }

    /**
     * Logs a generic event of the specified type for the given entity.
     *
     * @param joinPoint the join point of the intercepted method call
     * @param loggable  the entity involved in the event
     * @param eventType the type of event to log
     */
    @Override
    public void logEvent(JoinPoint joinPoint, Loggable loggable, LogEventType eventType) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, eventType, loggable);
        logService.info(logEvent.toString());
    }

    /**
     * Logs a generic event with a custom message for the given entity.
     *
     * @param joinPoint the join point of the intercepted method call
     * @param loggable  the entity involved in the event
     * @param message   a custom message describing the event
     */
    public void logEvent(JoinPoint joinPoint, Loggable loggable, String message) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, message, loggable);
        logService.info(logEvent.toString());
    }
}
