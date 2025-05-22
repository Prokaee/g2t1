package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;

/**
 * Generic logger interface for logging lifecycle events of entities implementing {@link Loggable}.
 *
 * @param <T> the type of the loggable entity
 */
public interface Logger<T extends Loggable> {

    /**
     * Logs the creation event of the given loggable entity.
     *
     * @param joinPoint the join point representing the method invocation
     * @param loggable the entity being created
     */
    void logCreate(JoinPoint joinPoint, T loggable);

    /**
     * Logs the update event of the given loggable entity.
     *
     * @param joinPoint the join point representing the method invocation
     * @param loggable the entity being updated
     */
    void logUpdate(JoinPoint joinPoint, T loggable);

    /**
     * Logs the deletion event of the given loggable entity.
     *
     * @param joinPoint the join point representing the method invocation
     * @param loggable the entity being deleted
     */
    void logDelete(JoinPoint joinPoint, T loggable);

    /**
     * Logs a general event of the given loggable entity with a specified event type.
     *
     * @param joinPoint the join point representing the method invocation
     * @param loggable the entity related to the event
     * @param logEventType the type of event being logged
     */
    void logEvent(JoinPoint joinPoint, T loggable, LogEventType logEventType);
}
