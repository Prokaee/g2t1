package at.qe.skeleton.logger;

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

    @Autowired
    public LogAspect(LogService logService, LogFactory logFactory, CommonService commonService) {
        this.logService = logService;
        this.logFactory = logFactory;
        this.commonService = commonService;
    }

    @AfterReturning(value = "execution(* at.qe.skeleton.services.*.delete*(..)) && args(persistable)")
    public void logAfterDelete(JoinPoint joinpoint, Persistable<Long> persistable) {

        String message = methodInvoker(joinpoint, persistable);
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.DELETED,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                persistable
        );
        logService.info(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void logBeforeCreate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || !persistable.isNew()) {
            return;
        }

        String message = methodInvoker(joinpoint, persistable) + "\n";
        LocalDateTime now = LocalDateTime.now();
        Userx currentUser = commonService.getAuthenticatedUser();

        LogEvent logEvent = new LogEvent(
                currentUser,
                LogSeverity.INFO,
                LogEventType.CREATED,
                now.toLocalDate(),
                now.toLocalTime(),
                message,
                persistable
        );
        logService.info(logEvent.toString());
    }

    @Before(value = "execution(* at.qe.skeleton.services.*.save*(..)) && args(persistable)")
    public void logBeforeUpdate(JoinPoint joinpoint, Persistable<Long> persistable) {
        if (persistable == null || persistable.isNew()) {
            return;
        }

        UpdateLogger updateLogger = logFactory.getLog(persistable);

        String message = methodInvoker(joinpoint, persistable);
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
                persistable
        );
        logService.info(logEvent.toString());
    }

    public String methodInvoker(JoinPoint joinpoint, Persistable<Long> persistable) {
        String methodName = joinpoint.getSignature().getName();
        Object[] args = joinpoint.getArgs();

        StringBuilder message = new StringBuilder();

        message.append(String.format("Called Method: %s(", methodName));

        int n = 1;
        for (Object arg : args) {
            if (args.length == n) {
                n = 0;
            }
            if (arg instanceof Loggable loggableArg) {
                message.append(loggableArg).append(", ".repeat((int)Math.signum(n)));
            }
            else {
                message.append("(Not Loggable)").append(arg.toString()).append(", ".repeat(n));
            }
        }
        message.append(")");
        return message.toString();
    }
}
