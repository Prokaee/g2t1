package at.qe.skeleton.logger;

import at.qe.skeleton.exceptions.ErrorException;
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

    @Pointcut("within(at.qe.skeleton.services..*) || within(at.qe.skeleton.mappers..*) || within(at.qe.skeleton.controllers..*) || within(at.qe.skeleton.logger..*)")
    public void pointcuts(){}

    @Autowired
    public LogAspect(LogService logService, LogFactory logFactory, CommonService commonService) {
        this.logService = logService;
        this.logFactory = logFactory;
        this.commonService = commonService;
    }

    @AfterReturning(pointcut = "execution(* at.qe.skeleton.services.*.delete*(..)) && args(loggable)")
    public void logAfterDelete(JoinPoint joinpoint, Loggable loggable) {

        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.DELETED,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                loggable
        );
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

        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.CREATED,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                loggable
        );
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

        String message = Spy.invokeMethod(joinpoint);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                severity,
                LogEventType.EXCEPTION,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                e
        );

        logService.error(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void logBeforeUpdate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || persistable.isNew()) {
            return;
        }

        if (!(persistable instanceof Loggable loggable)) {
            throw new NotLoggableException(persistable + " is not a loggable");
        }

        UpdateLogger updateLogger = logFactory.getLog(persistable);

        String message = Spy.invokeMethod(joinpoint);
        Diff changes = updateLogger.getDiff(persistable);
        if (changes != null) {
            message = message + "\n" + changes.prettyPrint();
        } else {
            message = message + "\n" + "Diff:\n* But there were no differences.";
        }
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.UPDATED,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                loggable
        );
        logService.info(logEvent.toString());
    }
}
