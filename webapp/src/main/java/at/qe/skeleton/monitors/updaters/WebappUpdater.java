package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.dtos.PlaybackStateFrontendDTO;
import at.qe.skeleton.dtos.PlaybackStateRaspberryPiDTO;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.CommonService;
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
    private final CommonService commonService;
    private RestTemplate restTemplate;
    private final EntityNotificationService entityNotificationService;

    public WebappUpdater(EntityNotificationService entityNotificationService, CommonService commonService) {
        this.entityNotificationService = entityNotificationService;
        this.commonService = commonService;
    }

    @Async
    public CompletableFuture<PlaybackStateFrontendDTO> handlePlaybackStateRequest(Cluster cluster) {
        Map<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> responses = new HashMap<>();
        cluster.getRaspberryPis().parallelStream().forEach(raspberryPi -> {
            responses.put(raspberryPi, get(raspberryPi, "http://%s:%s/playback-info"));
        });
        Map<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> errors = new HashMap<>();
        PlaybackStateRaspberryPiDTO validState = null;
        for (Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> entry : responses.entrySet()) {
            if(entry.getValue() != null && entry.getValue().getStatusCode() == HttpStatus.OK) {
                validState = entry.getValue().getBody();
            }
            else {
                errors.put(entry.getKey(), entry.getValue());
            }
        }
        for (Map.Entry<RaspberryPi, ResponseEntity<PlaybackStateRaspberryPiDTO>> entry : errors.entrySet()) {
            EntityNotification notification = new EntityNotification("RaspberryPi", entry.getKey().getClass().getSimpleName(), Inbox.NETWORK_ADMINISTRATION);
            try{
                if(entry.getKey().getCluster().getNetwork().getId() != null){
                    notification.setInboxKeys(Set.of(entry.getKey().getCluster().getNetwork().getId()));
                }
                String body = "RaspberryPi with id %s within cluster %s: an error has occurred during a %s-operation. Code: %s\nPlease synchronise RaspberryPi!";
                String code = entry.getValue() != null ? entry.getValue().getStatusCode().toString() : "no response from RaspberryPi";
                notification.setBody(body.formatted(entry.getKey().getId(), entry.getKey().getCluster().getName(), "fetch", code));
            }
            catch (NullPointerException ignored){}
            entityNotificationService.save(notification);
        }
        Map<Long, String> errorResponsesForDTO = new HashMap<>();
        errors.forEach((key, value) -> {
            errorResponsesForDTO.put(key.getGenerateId(), value.toString());
        });
        if(validState == null) {
            return CompletableFuture.completedFuture(new PlaybackStateFrontendDTO(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    errorResponsesForDTO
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
                    errorResponsesForDTO
            ));
        }
    }


    private ResponseEntity<PlaybackStateRaspberryPiDTO> get(RaspberryPi raspberryPi, String url) {
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), PlaybackStateRaspberryPiDTO.class);
    }
}
