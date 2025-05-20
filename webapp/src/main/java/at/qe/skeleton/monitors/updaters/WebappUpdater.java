package at.qe.skeleton.monitors.updaters;


import at.qe.skeleton.dtos.*;

import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Service responsible for updating the web application with
 * playback and night mode states from RaspberryPi devices in clusters.
 */
@Service
public class WebappUpdater {
    private final static String PORT = "8001";
    private final CommonService commonService;
    private RestTemplate restTemplate;
    private final EntityNotificationService entityNotificationService;

    @Autowired
    public WebappUpdater(EntityNotificationService entityNotificationService, CommonService commonService, RestTemplate restTemplate) {
        this.entityNotificationService = entityNotificationService;
        this.commonService = commonService;
        this.restTemplate = restTemplate;
    }

    /**
     * Asynchronously fetches playback states from all RaspberryPis in the given cluster.
     * Returns a CompletableFuture wrapping a PlaybackStateFrontendDTO containing either
     * the first successful playback state or error notifications if none are successful.
     *
     * @param cluster The cluster from which to fetch playback state.
     * @return CompletableFuture with PlaybackStateFrontendDTO containing playback info or errors.
     */
    @Async
    public CompletableFuture<PlaybackStateFrontendDTO> handlePlaybackStateRequest(Cluster cluster) {
        Map<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> responses = new HashMap<>();
        cluster.getRaspberryPis().parallelStream().forEach(raspberryPi -> {
            responses.put(raspberryPi, getPlaybackState(raspberryPi, "http://%s:%s/playback-info"));
        });

        PlaybackStateRaspberryPiDTO validState = null;
        for(Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> responseEntry : responses.entrySet()) {
            try{
                if(responseEntry.getValue().getStatusCode().equals(HttpStatus.OK)) {
                    validState = responseEntry.getValue().getBody();
                }
            }
            catch(NullPointerException ignored){}
        }



        if(validState == null) {
            return CompletableFuture.completedFuture(new PlaybackStateFrontendDTO(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    generateErrorNotifications(responses)
            ));
        }
        else {

            Song song = validState.currentSong() != null ? commonService.loadSong(validState.currentSong()) : null;
            Playlist playlist = validState.currentPlaylist() != null ? commonService.loadPlaylist(validState.currentPlaylist()) : null;

            return CompletableFuture.completedFuture(new PlaybackStateFrontendDTO(
                    validState.clusterId(),
                    validState.isPlaying(),
                    validState.currentSong(),
                    validState.currentPlaylist(),
                    song != null ? song.getTitle() : null,
                    playlist != null ? playlist.getTitle() : null,
                    generateErrorNotifications(responses)
            ));
        }
    }

    /**
     * Asynchronously fetches night mode states for all RaspberryPis associated with the room's cluster.
     * Returns a CompletableFuture wrapping a NightModeStateWebappDTO containing either
     * the first successful night mode state or error notifications if none are successful.
     *
     * @param room The room whose cluster's RaspberryPis are queried.
     * @return CompletableFuture with NightModeStateWebappDTO containing night mode info or errors.
     */
    @Async
    public CompletableFuture<NightModeStateWebappDTO> handleNightModeRequest(Room room) {
        Map<RaspberryPi, ResponseEntity<NightModeStateRaspberryPiDTO>> responses = new HashMap<>();
        room.getCluster().getRaspberryPis().parallelStream().forEach(raspberryPi -> {
            responses.put(raspberryPi, getNightModeState(raspberryPi, "http://%s:%s//nightmode-info/" + room.getId()));
        });
        NightModeStateRaspberryPiDTO validState = null;
        for(Map.Entry<RaspberryPi, ResponseEntity<NightModeStateRaspberryPiDTO>> entry : responses.entrySet()){
            try{
                if(entry.getValue().getStatusCode().equals(HttpStatus.OK)) {
                    validState = entry.getValue().getBody();
                }
            }
            catch(NullPointerException ignored){}
        }
        if(validState == null) {
            return CompletableFuture.completedFuture(new NightModeStateWebappDTO(
                    null,
                    generateErrorNotifications(responses)
            ));
        }
        else {
            return CompletableFuture.completedFuture(new NightModeStateWebappDTO(
                    validState.isNightModeActive(),
                    generateErrorNotifications(responses)
            ));
        }
    }

    /**
     * Generates error notifications for RaspberryPis that returned null or non-OK HTTP responses.
     * Notifications are saved via EntityNotificationService. Also returns a map of RaspberryPi IDs
     * to error messages for use in DTOs.
     *
     * @param responses Map of RaspberryPi to their HTTP response entities.
     * @param <T> The type of DTO contained in the ResponseEntity.
     * @return Map from RaspberryPi generated ID to error message.
     */
    private <T extends GrooveTrailDTO> Map<Long, String> generateErrorNotifications(Map<RaspberryPi, ResponseEntity<T>> responses) {
        Map<RaspberryPi, String> errors = new HashMap<>();
        PlaybackStateRaspberryPiDTO validState = null;
        for (Map.Entry<RaspberryPi, ResponseEntity<T>> entry : responses.entrySet()) {
            if(entry.getValue() == null || entry.getValue().getStatusCode() != HttpStatus.OK) {
                errors.put(entry.getKey(), entry.getValue().toString());
            }
        }
        for (Map.Entry<RaspberryPi, String > entry : errors.entrySet()) {
            EntityNotification notification = new EntityNotification("RaspberryPi", entry.getKey().getClass().getSimpleName(), Inbox.NETWORK_ADMINISTRATION);
            try{
                if(entry.getKey().getCluster().getNetwork().getId() != null){
                    notification.setInboxKeys(Set.of(entry.getKey().getCluster().getNetwork().getId()));
                }
                String body = "RaspberryPi with id %s within cluster %s: an error has occurred during a %s-operation. Code: %s\nPlease synchronise RaspberryPi!";
                String code = entry.getValue() != null ? entry.getValue(): "no response from RaspberryPi";
                notification.setBody(body.formatted(entry.getKey().getId(), entry.getKey().getCluster().getName(), "fetch", code));
            }
            catch (NullPointerException ignored){}
            entityNotificationService.save(notification);
        }
        Map<Long, String> errorResponsesForDTO = new HashMap<>();
        for(Map.Entry<RaspberryPi, String> entry : errors.entrySet()) {
            errorResponsesForDTO.put(entry.getKey().getGenerateId(), entry.getValue());
        }
        return errorResponsesForDTO;
    }

    /**
     * Retrieves the playback state from a given RaspberryPi by sending an HTTP GET request.
     *
     * @param raspberryPi The RaspberryPi to query.
     * @param url The URL template with placeholders for IP and port.
     * @return ResponseEntity containing PlaybackStateRaspberryPiDTO.
     */
    private ResponseEntity<PlaybackStateRaspberryPiDTO> getPlaybackState(RaspberryPi raspberryPi, String url) {
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), PlaybackStateRaspberryPiDTO.class);
    }

    /**
     * Retrieves the night mode state from a given RaspberryPi by sending an HTTP GET request.
     *
     * @param raspberryPi The RaspberryPi to query.
     * @param url The URL template with placeholders for IP and port.
     * @return ResponseEntity containing NightModeStateRaspberryPiDTO.
     */
    private ResponseEntity<NightModeStateRaspberryPiDTO> getNightModeState(RaspberryPi raspberryPi, String url) {
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), NightModeStateRaspberryPiDTO.class);
    }
}
