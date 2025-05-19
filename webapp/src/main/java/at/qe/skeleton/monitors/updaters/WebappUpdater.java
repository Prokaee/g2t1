package at.qe.skeleton.monitors.updaters;

<<<<<<< Updated upstream
import at.qe.skeleton.dtos.PlaybackStateDTO;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
=======
import at.qe.skeleton.dtos.*;
>>>>>>> Stashed changes
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Service
public class WebappUpdater {
    private final static String PORT = "8001";
    private RestTemplate restTemplate;
    private final EntityNotificationService entityNotificationService;

    public WebappUpdater(EntityNotificationService entityNotificationService) {
        this.entityNotificationService = entityNotificationService;
    }

    @Async
    public CompletableFuture<PlaybackStateDTO> handlePlaybackStateRequest(Cluster cluster) {
        Map<RaspberryPi, ResponseEntity<PlaybackStateDTO>> responses = new HashMap<>();
        cluster.getRaspberryPis().parallelStream().forEach(raspberryPi -> {
            responses.put(raspberryPi, getPlaybackState(raspberryPi, "http://%s:%s/playback-info"));
        });
<<<<<<< Updated upstream
        Map<RaspberryPi, ResponseEntity<PlaybackStateDTO>> errors = new HashMap<>();
        PlaybackStateDTO validState = null;
        for (Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateDTO>> entry : responses.entrySet()) {
            if(entry.getValue() != null && entry.getValue().getStatusCode() == HttpStatus.OK) {
                validState = entry.getValue().getBody();
            }
            else {
                errors.put(entry.getKey(), entry.getValue());
            }
        }
        for (Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateDTO>> entry : errors.entrySet()) {
            EntityNotification notification = new EntityNotification("RaspberryPi", entry.getKey().getClass().getSimpleName(), Inbox.NETWORK_ADMINISTRATION);
=======
        PlaybackStateRaspberryPiDTO validState = null;
        for(Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> responseEntry : responses.entrySet()) {
>>>>>>> Stashed changes
            try{
                if(responseEntry.getValue().getStatusCode().equals(HttpStatus.OK)) {
                    validState = responseEntry.getValue().getBody();
                }
            }
            catch(NullPointerException ignored){}
        }
<<<<<<< Updated upstream
        if(validState == null) {
            throw new CouldNotConnectToRaspberryPiException("Could not receive a valid response from a single raspberryPi within cluster: " + cluster.getName());
=======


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
            return CompletableFuture.completedFuture(new PlaybackStateFrontendDTO(
                    validState.clusterId(),
                    validState.isPlaying(),
                    validState.currentSong(),
                    validState.currentPlaylist(),
                    commonService.loadSong(validState.currentSong()).getTitle(),
                    commonService.loadPlaylist(validState.currentPlaylist()).getTitle(),
                    generateErrorNotifications(responses)
            ));
        }
    }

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
>>>>>>> Stashed changes
        }
        return CompletableFuture.completedFuture(validState);
    }


<<<<<<< Updated upstream
    private ResponseEntity<PlaybackStateDTO> get(RaspberryPi raspberryPi, String url) {
=======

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


    private ResponseEntity<PlaybackStateRaspberryPiDTO> getPlaybackState(RaspberryPi raspberryPi, String url) {
>>>>>>> Stashed changes
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), PlaybackStateDTO.class);
    }

    private ResponseEntity<NightModeStateRaspberryPiDTO> getNightModeState(RaspberryPi raspberryPi, String url) {
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), NightModeStateRaspberryPiDTO.class);
    }
}
