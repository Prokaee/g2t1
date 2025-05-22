package at.qe.skeleton.monitors.interceptors;

import org.aspectj.lang.ProceedingJoinPoint;

/**
 * Interface defining methods to intercept and handle operations around
 * entity save and delete actions.
 */
public interface Interceptor {
    /**
     * Intercepts around the save operation of an entity.
     *
     * @param joinPoint the join point representing the save method invocation
     * @return the result of the save operation, typically the saved entity
     * @throws Throwable if the intercepted method throws any exception
     */
    Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable;

    /**
     * Intercepts around the delete operation of an entity.
     *
     * @param joinPoint the join point representing the delete method invocation
     * @return the result of the delete operation
     * @throws Throwable if the intercepted method throws any exception
     */
    Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable;
}
