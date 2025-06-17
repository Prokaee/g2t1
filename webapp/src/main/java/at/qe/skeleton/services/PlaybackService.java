package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Service class responsible for managing playback operations on Raspberry Pi clusters.
 * It provides methods to start, stop, and skip playback actions on clusters by delegating requests
 * to the RaspberryPiUpdater and handling the response asynchronously.
 */
@Service
public class PlaybackService {
    private final CommonService commonService;
    private final RaspberryPiUpdater raspberryPiUpdater;
    private final ExceptionLogger exceptionLogger;

    @Autowired
    public PlaybackService(CommonService commonService, RaspberryPiUpdater raspberryPiUpdater, ExceptionLogger exceptionLogger) {
        this.commonService = commonService;
        this.raspberryPiUpdater = raspberryPiUpdater;
        this.exceptionLogger = exceptionLogger;
    }

    /**
     * Starts the default playback for the cluster identified by the given id.
     *
     * @param id the id of the cluster to start playback on
     * @return a map of RaspberryPi IDs to conflict messages, if any conflicts occur during playback start
     */
    public Map<Long, String> startPlaybackDefault(Long id) {
        return playbackRequestDefault(id, PlaybackAction.START_DEFAULT);
    }

    /**
     * Starts the alternative playback for the cluster identified by the given id.
     *
     * @param id the id of the cluster to start alternative playback on
     * @return a map of RaspberryPi IDs to conflict messages, if any conflicts occur during playback start
     */
    public Map<Long, String> startPlaybackAlternative(Long id) {
        return playbackRequestDefault(id, PlaybackAction.START_ALTERNATIVE);
    }

    /**
     * Stops the playback for the cluster identified by the given id.
     *
     * @param id the id of the cluster to stop playback on
     * @return a map of RaspberryPi IDs to conflict messages, if any conflicts occur during playback stop
     */
    public Map<Long, String> stopPlayback(Long id) {
        return playbackRequestDefault(id, PlaybackAction.STOP);
    }

    /**
     * Skips the current playback for the cluster identified by the given id.
     *
     * @param id the id of the cluster to skip playback on
     * @return a map of RaspberryPi IDs to conflict messages, if any conflicts occur during playback skip
     */
    public Map<Long, String> skipPlayback(Long id) {
        return playbackRequestDefault(id, PlaybackAction.SKIP);
    }

    /**
     * Internal helper method that handles playback requests for clusters with specified playback actions.
     * It loads the cluster by id, delegates the playback action to the RaspberryPiUpdater,
     * waits for the asynchronous response, and collects any conflicts.
     *
     * @param id the id of the cluster
     * @param action the playback action to perform
     * @return a map of RaspberryPi IDs to conflict messages, or null if an exception occurs
     */
    private Map<Long, String> playbackRequestDefault(Long id, PlaybackAction action) {
        Cluster cluster = commonService.loadCluster(id);
        CompletableFuture<Map<RaspberryPi, String>> futureConflictMap = new CompletableFuture<>();
        Userx currentUser = commonService.getAuthenticatedUser();
        Long responsibleUserId = currentUser != null ? currentUser.getId() : null;
        if(action.equals(PlaybackAction.START_DEFAULT)){
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), "start-default",responsibleUserId);
        }
        else if(action.equals(PlaybackAction.START_ALTERNATIVE)){
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), "start-alternative",responsibleUserId);
        }
        else {
            futureConflictMap = raspberryPiUpdater.handlePlaybackRequestDefault(Set.of(cluster), action.toString().toLowerCase(),responsibleUserId);
        }

        Map<Long, String> conflicts = new HashMap<>();
        try {
            Map<RaspberryPi, String> conflictMap = futureConflictMap.get();
            for (Map.Entry<RaspberryPi, String> entry : conflictMap.entrySet()) {
                conflicts.put(entry.getKey().getId(), entry.getValue());
            }
            return conflicts;
        } catch (ExecutionException | InterruptedException e) {
            Thread.currentThread().interrupt();
            Throwable cause = e.getCause();
            exceptionLogger.logException("playbackRequest", String.format("%s, %s", id, action), cause);
            return null;
        }
    }
}
