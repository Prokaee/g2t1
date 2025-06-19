package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for logging exceptions that occur during method execution.
 * <p>
 * Provides methods to log exceptions either by capturing the join point of the
 * intercepted method or by specifying method details explicitly.
 * </p>
 */
@Service
public class ExceptionLogger {

    private final LogService logService;

    @Autowired
    public ExceptionLogger(LogService logService) {
        this.logService = logService;
    }

    /**
     * Logs an exception that was thrown during the execution of a method intercepted by AspectJ.
     *
     * @param joinPoint the join point representing the method execution where the exception occurred
     * @param throwable the exception to log
     */
    public void logException(JoinPoint joinPoint, Throwable throwable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogSeverity.ERROR, throwable);
        logService.error(logEvent.toString());
    }

    /**
     * Logs an exception by explicitly specifying the method name and parameters where the exception occurred.
     *
     * @param methodName the name of the method where the exception occurred
     * @param params     the string representation of the method parameters
     * @param throwable  the exception to log
     */
    public void logException(String methodName, String params, Throwable throwable) {
        LogEvent logEvent = logService.createLogEvent(methodName, params, LogSeverity.ERROR, throwable);
        logService.error(logEvent.toString());
    }
}
