package at.qe.skeleton.monitors.interceptors;

import org.aspectj.lang.ProceedingJoinPoint;

public interface Interceptor {
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint);
    public void interceptAroundDelete(ProceedingJoinPoint joinPoint);
}
