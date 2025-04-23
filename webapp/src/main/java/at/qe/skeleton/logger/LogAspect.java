package at.qe.skeleton.logger;

import at.qe.skeleton.exceptions.FatalException;
import at.qe.skeleton.exceptions.NotLoggableException;
import at.qe.skeleton.exceptions.WarningException;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.*;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.javers.core.diff.Diff;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Persistable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class LogAspect {
    private final LogService logService;
    private final LogFactory logFactory;
    private final CommonService commonService;

    @Pointcut("within(at.qe.skeleton.services..*) || within(at.qe.skeleton.mappers..*) || within(at.qe.skeleton.controllers..*)")
    public void pointcuts(){}

    @Pointcut("within(at.qe.skeleton.logger..*)")
    public void loggableExceptions(){}

    @Autowired
    public LogAspect(LogService logService, LogFactory logFactory, CommonService commonService) {
        this.logService = logService;
        this.logFactory = logFactory;
        this.commonService = commonService;
    }

    @AfterReturning(pointcut = "execution(* at.qe.skeleton.services.*.delete*(..)) && args(loggable)")
    public void logAfterDelete(JoinPoint joinpoint, Loggable loggable) {

        LogEvent logEvent = createLogEvent(joinpoint, LogEventType.DELETED, loggable);
        logService.info(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void logBeforeCreate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || !persistable.isNew()) {
            return;
        }

        if (!(persistable instanceof Loggable loggable)) {
            throw new NotLoggableException(persistable + " is not a loggable");
        }

        LogEvent logEvent = createLogEvent(joinpoint, LogEventType.CREATED, loggable);

        logService.info(logEvent.toString());
    }

    @AfterThrowing(pointcut = "pointcuts()", throwing = "e")
    public void logAfterException(JoinPoint joinpoint, Throwable e) {
        LogSeverity severity = LogSeverity.ERROR;
        if (e instanceof WarningException) {
            severity = LogSeverity.WARNING;
        } else if (e instanceof FatalException) {
            severity = LogSeverity.FATAL;
        }

        LogEvent logEvent = createLogEvent(joinpoint, severity, e);

        logService.error(logEvent.toString());
    }

    @AfterThrowing(pointcut = "loggableExceptions()", throwing = "e")
    public void logAfterLoggableException(JoinPoint joinpoint, Throwable e) {
        LogSeverity severity = LogSeverity.ERROR;
        if (e instanceof WarningException) {
            severity = LogSeverity.WARNING;
        }
        LogEvent logEvent = createLogEvent(joinpoint, severity, e);
        logService.warn(logEvent.toString());
    }
    /**
    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void logBeforeUpdate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || persistable.isNew()) {
            return;
        }
        if (!(persistable instanceof Loggable loggable)) {
            throw new NotLoggableException(persistable + " is not a loggable");
        }

        UpdateLogger updateLogger = logFactory.getLog(persistable);

        LogEvent logEvent = createLogEvent(joinpoint, LogEventType.UPDATED, loggable);

        Diff changes = updateLogger.getDiff(persistable);
        if (changes != null) {
            logEvent.setMessage(logEvent.getMessage() + "\n" + changes.prettyPrint());
        } else {
            logEvent.setMessage(logEvent.getMessage() + "\n" + "Diff:\n* But there were no differences.");
        }

        logService.info(logEvent.toString());
    }**/

    private LogEvent createLogEvent(JoinPoint joinpoint, LogEventType logEventType, Loggable loggable) {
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

    private LogEvent createLogEvent(JoinPoint joinpoint, LogSeverity logSeverity, Throwable throwable) {
        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser;
        try {
            currentUser = commonService.getAuthenticatedUser();
        } catch (Throwable e) {
            currentUser = null;
        }

        return new LogEvent(
                currentUser,
                logSeverity,
                LogEventType.EXCEPTION,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                throwable
        );
    }
}
