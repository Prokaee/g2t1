package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.ErrorException;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ErrorInterceptor {
    private final ExceptionLogger exceptionLogger;

    public ErrorInterceptor(ExceptionLogger exceptionLogger) {
        this.exceptionLogger = exceptionLogger;
    }

    @AfterThrowing(value = "execution(* at.qe.skeleton.services..*(..))", throwing = "ex")
    public void interceptAfterThrowingFromService(JoinPoint joinPoint, Throwable ex) throws Throwable {
        try {
            exceptionLogger.logException(joinPoint, ex);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterThrowing(value = "execution(* at.qe.skeleton.monitors.interceptors..*(..))", throwing = "ex")
    public void afterThrowingErrorExceptionFromInterceptors(JoinPoint joinPoint, ErrorException ex) {
        exceptionLogger.logException(joinPoint, ex);
    }
}
