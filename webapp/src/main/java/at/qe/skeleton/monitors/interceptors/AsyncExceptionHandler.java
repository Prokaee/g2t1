package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.monitors.logger.ExceptionLogger;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Implementation of {@link AsyncUncaughtExceptionHandler} that logs uncaught exceptions
 * thrown by asynchronous methods.
 * <p>
 * Uses an {@link ExceptionLogger} to record the method name, parameters, and exception details.
 */
@Component
public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

    private final ExceptionLogger exceptionLogger;

    public AsyncExceptionHandler(ExceptionLogger exceptionLogger) {
        this.exceptionLogger = exceptionLogger;
    }

    /**
     * Handles uncaught exceptions thrown from asynchronous methods by logging the exception
     * along with the method name and parameters.
     * <p>
     * Any exceptions thrown during logging are caught and printed to standard error.
     *
     * @param ex     the uncaught exception thrown
     * @param method the method where the exception was thrown
     * @param params the parameters passed to the method
     */
    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        try {
            exceptionLogger.logException(method.getName(), Arrays.toString(params), ex);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
