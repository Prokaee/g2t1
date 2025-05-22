package at.qe.skeleton.configs;

import at.qe.skeleton.monitors.interceptors.AsyncExceptionHandler;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executor;

/**
 * Configuration class to enable and configure asynchronous method execution.
 * Implements AsyncConfigurer to provide a custom async executor and
 * a handler for uncaught exceptions in async methods.
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    private final AsyncExceptionHandler asyncExceptionHandler;

    /**
     * Constructor injecting the custom AsyncExceptionHandler.
     *
     * @param asyncExceptionHandler the handler for async uncaught exceptions
     */
    public AsyncConfig(AsyncExceptionHandler asyncExceptionHandler) {
        this.asyncExceptionHandler = asyncExceptionHandler;
    }

    /**
     * Returns the Executor for asynchronous methods.
     * Return null to use the default executor.
     *
     * @return the async Executor or null for default
     */
    @Override
    public Executor getAsyncExecutor() {
        return null;
    }

    /**
     * Returns the AsyncUncaughtExceptionHandler used to handle exceptions
     * thrown from asynchronous methods with void return type.
     *
     * @return the async uncaught exception handler
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return asyncExceptionHandler;
    }
}
