package at.qe.skeleton.monitors.interceptors;

import org.aspectj.lang.ProceedingJoinPoint;

public interface Interceptor {
    Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable;
    Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable;
}
