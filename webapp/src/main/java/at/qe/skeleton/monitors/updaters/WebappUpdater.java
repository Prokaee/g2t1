package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.dtos.PlaybackStateRaspberryPiDTO;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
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
    public CompletableFuture<PlaybackStateRaspberryPiDTO> handlePlaybackStateRequest(Cluster cluster) {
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
        if(validState == null) {
            throw new CouldNotConnectToRaspberryPiException("Could not receive a valid response from a single raspberryPi within cluster: " + cluster.getName());
        }
        return CompletableFuture.completedFuture(validState);
    }


    private ResponseEntity<PlaybackStateRaspberryPiDTO> get(RaspberryPi raspberryPi, String url) {
        String ip = raspberryPi.getIpAddress();
        return restTemplate.getForEntity(url.formatted(ip, PORT), PlaybackStateRaspberryPiDTO.class);
    }
}
