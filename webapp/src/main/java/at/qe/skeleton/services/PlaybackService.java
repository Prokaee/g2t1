package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.BadReturnFromRaspberryPiException;
import at.qe.skeleton.exceptions.ErrorException;
import at.qe.skeleton.exceptions.NotificationNotGeneratedException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class PlaybackService {
    private final RestTemplate restTemplate;
    private final CommonService commonService;
    private final RaspberryPiUpdater raspberryPiUpdater;
    private final ExceptionLogger exceptionLogger;

    @Autowired
    public PlaybackService(RestTemplate restTemplate, CommonService commonService, RaspberryPiUpdater raspberryPiUpdater, ExceptionLogger exceptionLogger) {
        this.restTemplate = restTemplate;
        this.commonService = commonService;
        this.raspberryPiUpdater = raspberryPiUpdater;
        this.exceptionLogger = exceptionLogger;
    }

    public Map<Long, String> startPlaybackDefault(Long id) {
        return playbackRequestDefault(id, PlaybackAction.START_DEFAULT);
    }

    public Map<Long, String> startPlaybackAlternative(Long id) {
        return playbackRequestDefault(id, PlaybackAction.START_ALTERNATIVE);
    }

    public Map<Long, String> stopPlayback(Long id) {
        return playbackRequestDefault(id, PlaybackAction.STOP);
    }

    public Map<Long, String> skipPlayback(Long id) {
        return playbackRequestDefault(id, PlaybackAction.SKIP);
    }

    private Map<Long, String> playbackRequestDefault(Long id, PlaybackAction action) {
        Cluster cluster = commonService.loadCluster(id);
        CompletableFuture<Map<RaspberryPi, String>> futureConflictMap = new CompletableFuture<>();
        if(action.equals(PlaybackAction.START_DEFAULT)){
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), "start-default");
        }
        else if(action.equals(PlaybackAction.START_ALTERNATIVE)){
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), "start-alternative");
        }
        else {
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), action.toString().toLowerCase());
        }

        Map<Long, String> conflicts = new HashMap<>();
        try {
            Map<RaspberryPi, String> conflictMap = futureConflictMap.get();
            for (Map.Entry<RaspberryPi, String> entry : conflictMap.entrySet()) {
                conflicts.put(entry.getKey().getId(), entry.getValue());
            }
            return conflicts;
        } catch (ExecutionException | InterruptedException e) {
            Throwable cause = e.getCause();
            exceptionLogger.logException("playbackRequest", String.format("%s, %s", id, action), cause);
            return null;
        }
    }
}
