package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Room;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomLogger implements Logger<Room> {
    private final LogService logService;

    @Autowired
    public RoomLogger(LogService logService) {
        this.logService = logService;
    }

    @Override
    public void logCreate(JoinPoint joinPoint, Room loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.CREATED, loggable);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logUpdate(JoinPoint joinPoint, Room loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.UPDATED, loggable);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logDelete(JoinPoint joinPoint, Room loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.DELETED, loggable);
        logService.info(logEvent.getMessage());
    }
}
