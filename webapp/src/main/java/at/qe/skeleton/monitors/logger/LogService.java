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

    public String updateInfoPath(String path) {
        Path infoPath = Paths.get(path).normalize();
        infoPathStr = infoPath.toString();
        infoLogger.log("Info log path updated: " + infoPathStr);
        infoLogger.setLogFilePath(infoPathStr);
        createLogDirectory(infoPath.getParent());
        return infoPathStr;
    }

    private void createLogDirectory(Path logDirectory) {
        if (!Files.exists(logDirectory)) {
            try {
                Files.createDirectory(logDirectory);
            } catch (IOException e) {
                System.err.println("Failed to create log directory: " + e.getMessage());
            }
        }
    }

    public String updateErrorPath(String path) {
        Path errorPath = Paths.get(path).normalize();
        errorPathStr = errorPath.toString();

        errorLogger.setLogFilePath(errorPathStr);
        createLogDirectory(errorPath.getParent());
        return errorPathStr;
    }

    public List<String> getLogs() {
        try {
            return (Files.readAllLines(Paths.get(infoLogger.getLogFilePath())));
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void log(String message) {
        infoLogger.log(message);
    }

    public void info(String message) {
        infoLogger.log(message);
    }

    public void warn(String message) {
        errorLogger.log(message);
    }

    public void error(String message) {
        errorLogger.log(message);
    }

    public void fatal(String message) {
        errorLogger.log(message);
    }
}
