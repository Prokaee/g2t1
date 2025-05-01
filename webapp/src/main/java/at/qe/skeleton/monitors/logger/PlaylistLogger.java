package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Playlist;
import org.aspectj.lang.JoinPoint;
import org.springframework.stereotype.Service;

@Service
public class PlaylistLogger implements Logger<Playlist> {
    private final LogService logService;

    public PlaylistLogger(LogService logService) {
        this.logService = logService;
    }

    @Override
    public void logCreate(JoinPoint joinPoint, Playlist loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.CREATED, loggable);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logUpdate(JoinPoint joinPoint, Playlist loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.UPDATED, loggable);
        logService.info(logEvent.getMessage());
    }

    @Override
    public void logDelete(JoinPoint joinPoint, Playlist loggable) {
        LogEvent logEvent = logService.createLogEvent(joinPoint, LogEventType.DELETED, loggable);
        logService.info(logEvent.getMessage());
    }
}
