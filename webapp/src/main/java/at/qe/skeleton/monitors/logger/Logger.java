package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;

public interface Logger<T extends Loggable> {
    public void logCreate(JoinPoint joinPoint, T loggable);
    public void logUpdate(JoinPoint joinPoint, T loggable);
    public void logDelete(JoinPoint joinPoint, T loggable);
}
