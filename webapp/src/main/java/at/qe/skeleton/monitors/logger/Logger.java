package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;

public interface Logger<T extends Loggable> {
    void logCreate(JoinPoint joinPoint, T loggable);
    void logUpdate(JoinPoint joinPoint, T loggable);
    void logDelete(JoinPoint joinPoint, T loggable);
    void logEvent(JoinPoint joinPoint, T loggable, LogEventType logEventType);
}
