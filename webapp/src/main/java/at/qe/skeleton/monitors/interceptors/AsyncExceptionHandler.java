package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.monitors.logger.ExceptionLogger;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

@Component
public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

    private final ExceptionLogger exceptionLogger;

    public AsyncExceptionHandler(ExceptionLogger exceptionLogger) {
        this.exceptionLogger = exceptionLogger;
    }

    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        try {
            exceptionLogger.logException(method.getName(), Arrays.toString(params), ex);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
