package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.dtos.PlaybackStateDTO;
import at.qe.skeleton.exceptions.BadReturnFromRaspberryPiException;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.monitors.notifications.Notification;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Service
public class RaspberryPiUpdater {
    private final static String PORT = "8001";
    private RestTemplate restTemplate;
    private final EntityNotificationService entityNotificationService;

    @Autowired
    public RaspberryPiUpdater(RestTemplate restTemplate, EntityNotificationService entityNotificationService) {
        this.restTemplate = restTemplate;
        this.entityNotificationService = entityNotificationService;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        restTemplate.setRequestFactory(factory);
    }

    @Async
    public void handleNotificationRequest(Set<Cluster> clusters, String subject) {
        Map<RaspberryPi, String> responses = new HashMap<>();

        clusters.parallelStream().forEach(cluster -> {
            responses.putAll(send(cluster, "http://%s:%s/notify/" + subject));
        });
        generateErrorNotifications(responses, "notify-" + subject);
        handleReturnValues(responses);
    }
    @Async
    public void handleSingleNotificationRequest(RaspberryPi raspberryPi, String subject) {
        Map<RaspberryPi, String> responses = new HashMap<>(send(raspberryPi, subject));
        generateErrorNotifications(responses, "http://%s:%s/notify/" + subject);
    }

    @Async
    public CompletableFuture<Map<RaspberryPi, String>> handlePlaybackRequestDefault(Set<Cluster> clusters, String action) {
        Map<RaspberryPi, String> responses = new HashMap<>();

        clusters.parallelStream().forEach(cluster -> {
            responses.putAll(send(cluster, "http://%s:%s/playback/" + action));
        });
        generateErrorNotifications(responses, "playback-" + action);
        return CompletableFuture.completedFuture(responses);
    }

    public void handleReturnValues (Map<RaspberryPi, String> responses) {
        for (Map.Entry<RaspberryPi, String> entry : responses.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isEmpty() || !entry.getValue().startsWith("2")) {
                if (entry.getValue() == null) {
                    throw new CouldNotConnectToRaspberryPiException("Raspberry Pi update failed: Unable to connect");
                }
                throw new BadReturnFromRaspberryPiException("Bad return value from RaspberryPi: " + entry.getValue());
            }
        }
    }

    private void generateErrorNotifications(Map<RaspberryPi, String> responses, String action) {
        Map<RaspberryPi, String> errors = new HashMap<>();
        for(Map.Entry<RaspberryPi, String> entry : responses.entrySet()) {
            if(entry.getValue() == null || !entry.getValue().startsWith("2")){
                errors.put(entry.getKey(), entry.getValue());
            }
        }
        for(Map.Entry<RaspberryPi, String> entry : errors.entrySet()) {
            EntityNotification notification = new EntityNotification("RaspberryPi Error", entry.getKey().getClass().getSimpleName(), Inbox.NETWORK_ADMINISTRATION);
            String body = "RaspberryPi with id %s within cluster %s: an error has occurred during a %s-operation. Code: %s\nPlease synchronise RaspberryPi!";
            try{
                notification.setEntityId(entry.getKey().getId());
                Long networkId = entry.getKey().getCluster().getNetwork().getId();
                if(networkId != null) {
                    notification.setInboxKeys(Set.of(entry.getKey().getCluster().getNetwork().getId()));
                }
                String code = entry.getValue() != null ? entry.getValue() : "no response from RaspberryPi";
                notification.setBody(body.formatted(entry.getKey().getId(), entry.getKey().getCluster().getName(), action, code));
            }
            catch (NullPointerException e){
                return;
            }
            entityNotificationService.save(notification);
        }
    }

    private Map<RaspberryPi, String> send(Cluster cluster, String url) {
        Map<RaspberryPi, String> responses = new HashMap<>();
        cluster.getRaspberryPis().forEach(
                raspberryPi -> {
                    String ip = raspberryPi.getIpAddress();
                    String response;
                    try {
                        ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url.formatted(ip, PORT), null, Void.class);
                        response = responseEntity.getStatusCode().toString();
                    } catch (Exception e) {
                        response = null;
                    }
                    responses.put(raspberryPi, response);
                }
        );
        return responses;
    }

    private Map<RaspberryPi, String> send(RaspberryPi raspberryPi, String url) {
        Map<RaspberryPi, String> responses = new HashMap<>();
        String ip = raspberryPi.getIpAddress();
        String response;
        try {
            ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url.formatted(ip, PORT), null, Void.class);
            response = responseEntity.getStatusCode().toString();
        } catch (Exception e) {
            response = null;
        }
        responses.put(raspberryPi, response);
        return responses;
    }
}
