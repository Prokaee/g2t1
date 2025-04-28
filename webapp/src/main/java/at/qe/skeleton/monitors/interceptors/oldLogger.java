package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.FatalException;
import at.qe.skeleton.exceptions.NotLoggableException;
import at.qe.skeleton.exceptions.WarningException;
import at.qe.skeleton.monitors.logger.*;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.SensorStation;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Persistable;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class oldLogger {
    private final LogService logService;

    @Pointcut("within(at.qe.skeleton.services..*) || within(at.qe.skeleton.mappers..*) || within(at.qe.skeleton.controllers..*)")
    public void pointcuts(){}

    @Autowired
    public oldLogger(LogService logService) {
        this.logService = logService;
    }

    @AfterReturning(pointcut = "execution(* at.qe.skeleton.services.*.delete*(..)) && args(loggable)")
    public void afterDelete(JoinPoint joinpoint, Loggable loggable) {

        LogEvent logEvent = logService.createLogEvent(joinpoint, LogEventType.DELETED, loggable);
        logService.info(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void beforeCreate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || !persistable.isNew()) {
            return;
        }

        if (!(persistable instanceof Loggable loggable)) {
            throw new NotLoggableException(persistable + " is not a loggable");
        }

        LogEvent logEvent = logService.createLogEvent(joinpoint, LogEventType.CREATED, loggable);

        logService.info(logEvent.toString());
    }

    @AfterThrowing(pointcut = "pointcuts()", throwing = "e")
    public void afterException(JoinPoint joinpoint, Throwable e) {
        LogSeverity severity = LogSeverity.ERROR;
        if (e instanceof WarningException) {
            severity = LogSeverity.WARNING;
        } else if (e instanceof FatalException) {
            severity = LogSeverity.FATAL;
        }

        LogEvent logEvent = logService.createLogEvent(joinpoint, severity, e);

        logService.error(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void beforeUpdate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || persistable.isNew() || persistable instanceof SensorStation || persistable instanceof RaspberryPi) {
            return;
        }
        if (!(persistable instanceof Loggable loggable)) {
            throw new NotLoggableException(persistable + " is not a loggable");
        }

        LogEvent logEvent = logService.createLogEvent(joinpoint, LogEventType.UPDATED, loggable);

        logService.info(logEvent.toString());
    }


}
