package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.CommonService;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service responsible for creating log events and writing log messages to files.
 * Supports different log severities and handles user context retrieval.
 */
@Service
public class LogService {

    private final FileLogger infoLogger;
    private final FileLogger errorLogger;
    private final CommonService commonService;

    private String infoPathStr = Paths.get("info.log").toString();
    private String errorPathStr = Paths.get("error.log").toString();

    @Autowired
    public LogService(CommonService commonService) {
        infoLogger = new FileLogger(infoPathStr, true);
        errorLogger = new FileLogger(errorPathStr, true);
        this.commonService = commonService;
    }

    /**
     * Creates a log event with severity INFO and a specified event type.
     * Attempts to attach the currently authenticated user.
     *
     * @param joinpoint the join point representing the intercepted method
     * @param logEventType the type of the log event
     * @param loggable the entity related to the event
     * @return a new {@link LogEvent} instance
     */
    public LogEvent createLogEvent(JoinPoint joinpoint, LogEventType logEventType, Loggable loggable) {
        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser;
        try {
            currentUser = commonService.getAuthenticatedUser();
        } catch (Exception e) {
            currentUser = null;
        }

        return new LogEvent(
                currentUser,
                LogSeverity.INFO,
                logEventType,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                loggable
        );
    }

    /**
     * Creates a log event with severity INFO and a custom message appended.
     * Attempts to attach the currently authenticated user.
     *
     * @param joinpoint the join point representing the intercepted method
     * @param message additional message to append to the log
     * @param loggable the entity related to the event
     * @return a new {@link LogEvent} instance with event type OTHER
     */
    public LogEvent createLogEvent(JoinPoint joinpoint, String message, Loggable loggable) {
        message = Spy.invokeMethod(joinpoint) + message;
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser;
        try {
            currentUser = commonService.getAuthenticatedUser();
        } catch (Exception e) {
            currentUser = null;
        }

        return new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.OTHER,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                loggable
        );
    }

    /**
     * Creates a log event representing an exception with specified severity.
     *
     * @param joinpoint the join point representing the intercepted method
     * @param logSeverity severity level of the log event
     * @param throwable the exception to log
     * @return a new {@link LogEvent} instance with event type EXCEPTION
     */
    public LogEvent createLogEvent(JoinPoint joinpoint, LogSeverity logSeverity, Throwable throwable) {
        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();

        return new LogEvent(
                null,
                logSeverity,
                LogEventType.EXCEPTION,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                throwable
        );
    }

    /**
     * Creates a log event representing an exception with specified severity
     * using explicit method name and parameters.
     *
     * @param methodName the name of the method where the exception occurred
     * @param params string representation of the method parameters
     * @param logSeverity severity level of the log event
     * @param throwable the exception to log
     * @return a new {@link LogEvent} instance with event type EXCEPTION
     */
    public LogEvent createLogEvent(String methodName, String params, LogSeverity logSeverity, Throwable throwable) {
        String message = methodName + " " + params;
        LocalDateTime now = LocalDateTime.now();

        return new LogEvent(
                null,
                logSeverity,
                LogEventType.EXCEPTION,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                throwable
        );
    }

    /**
     * Reads and returns all lines from the info log file.
     * Returns an empty list in case of an IO error.
     *
     * @return list of log lines from the info log
     */
    public List<String> getLogs() {
        try {
            return (Files.readAllLines(Paths.get(infoLogger.getLogFilePath())));
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Writes a generic log message to the info log.
     *
     * @param message the message to log
     */
    public void log(String message) {
        infoLogger.log(message);
    }

    /**
     * Writes an info level log message.
     *
     * @param message the message to log
     */
    public void info(String message) {
        infoLogger.log(message);
    }

    /**
     * Writes a warning level log message to the error log.
     *
     * @param message the message to log
     */
    public void warn(String message) {
        errorLogger.log(message);
    }

    /**
     * Writes an error level log message to the error log.
     *
     * @param message the message to log
     */
    public void error(String message) {
        errorLogger.log(message);
    }
}
