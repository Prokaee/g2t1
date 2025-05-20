package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.ErrorException;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspect that intercepts exceptions thrown in service layer methods and interceptors,
 * logging them using the provided {@link ExceptionLogger}.
 */
@Aspect
@Component
public class ErrorInterceptor {
    private final ExceptionLogger exceptionLogger;

    public ErrorInterceptor(ExceptionLogger exceptionLogger) {
        this.exceptionLogger = exceptionLogger;
    }

    /**
     * Intercepts any exception thrown by methods in the service package
     * (at.qe.skeleton.services) and logs the exception.
     * Exceptions thrown during logging are caught and printed to standard error.
     *
     * @param joinPoint the join point where the exception was thrown
     * @param ex the exception thrown
     * @throws Throwable if rethrowing is necessary (not used here, but declared)
     */
    @AfterThrowing(value = "execution(* at.qe.skeleton.services..*(..))", throwing = "ex")
    public void interceptAfterThrowingFromService(JoinPoint joinPoint, Throwable ex) throws Throwable {
        try {
            exceptionLogger.logException(joinPoint, ex);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Intercepts exceptions of type {@link ErrorException} thrown by methods in
     * the interceptors package (at.qe.skeleton.monitors.interceptors..) and logs the exception.
     *
     * @param joinPoint the join point where the ErrorException was thrown
     * @param ex the ErrorException thrown
     */
    @AfterThrowing(value = "execution(* at.qe.skeleton.monitors.interceptors..*(..))", throwing = "ex")
    public void afterThrowingErrorExceptionFromInterceptors(JoinPoint joinPoint, ErrorException ex) {
        exceptionLogger.logException(joinPoint, ex);
    }
}
