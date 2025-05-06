package at.qe.skeleton.monitors.logger;

import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExceptionLogger {

    private final LogService logService;

    @Autowired
    public ExceptionLogger(LogService logService) {
        this.logService = logService;
    }

    public void logException(JoinPoint joinPoint, Throwable throwable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogSeverity.ERROR, throwable);
        logService.error(logEvent.toString());
    }

    public void logException(String methodName, String params, Throwable throwable) {
        LogEvent logEvent = logService.createLogEvent(methodName, params, LogSeverity.ERROR, throwable);
        logService.error(logEvent.toString());
    }
}
