package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.exceptions.BadReturnFromRaspberryPiException;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;


/**
 * Service responsible for sending update and notification requests to Raspberry Pi devices within clusters.
 * <p>
 * This class manages HTTP communication with Raspberry Pi units, handles asynchronous notification sending,
 * and processes responses including error handling and notification generation.
 * </p>
 */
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

    /**
     * Sends an asynchronous notification request to all Raspberry Pis in the provided clusters with the specified subject.
     * <p>
     * Responses are collected and checked for errors, which trigger error notifications and exceptions if needed.
     * </p>
     *
     * @param clusters the set of clusters containing Raspberry Pis to notify
     * @param subject  the subject suffix of the notification URL path
     */
    @Async
    public void handleNotificationRequest(Set<Cluster> clusters, String subject, Long responsibleUserId) {
        Map<RaspberryPi, String> responses = new HashMap<>();

        clusters.parallelStream().forEach(cluster -> {
            responses.putAll(send(cluster, "http://%s:%s/notify/" + subject));
        });
        generateErrorNotifications(responses, "notify-" + subject, responsibleUserId);
        handleReturnValues(responses);
    }

    /**
     * Sends an asynchronous notification request to a single Raspberry Pi with the specified subject.
     * <p>
     * Responses are checked and error notifications generated if necessary.
     * </p>
     *
     * @param raspberryPi the Raspberry Pi to notify
     * @param subject     the subject suffix of the notification URL path
     */
    @Async
    public void handleSingleNotificationRequest(RaspberryPi raspberryPi, String subject, Long responsibleUserId) {
        Map<RaspberryPi, String> responses = new HashMap<>(send(raspberryPi, "http://%s:%s/notify/" + subject));
        generateErrorNotifications(responses, "notify-" + subject, responsibleUserId);
    }


    /**
     * Sends an asynchronous playback action request to all Raspberry Pis in the provided clusters.
     * <p>
     * Returns a CompletableFuture with the responses for further processing.
     * Error notifications are generated for unsuccessful responses.
     * </p>
     *
     * @param clusters the set of clusters containing Raspberry Pis
     * @param action   the playback action to invoke on the Raspberry Pis
     * @return a CompletableFuture containing a map of Raspberry Pis to their response status codes
     */
    @Async
    public CompletableFuture<Map<RaspberryPi, String>> handlePlaybackRequestDefault(Set<Cluster> clusters, String action, Long responsibleUserId) {
        Map<RaspberryPi, String> responses = new HashMap<>();

        clusters.parallelStream().forEach(cluster -> {
            responses.putAll(send(cluster, "http://%s:%s/playback/" + action));
        });
        generateErrorNotifications(responses, "playback-" + action, responsibleUserId);
        return CompletableFuture.completedFuture(responses);
    }

    /**
     * Checks the responses from Raspberry Pis for errors.
     * <p>
     * Throws exceptions if any response is null, empty, or does not indicate a successful status code (starting with '2').
     * </p>
     *
     * @param responses map of Raspberry Pis to their response status codes
     * @throws CouldNotConnectToRaspberryPiException if a Raspberry Pi could not be reached (null response)
     * @throws BadReturnFromRaspberryPiException     if a Raspberry Pi returned an unsuccessful status code
     */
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

    /**
     * Generates error notifications for RaspberryPis that returned an error response.
     * It filters out RaspberryPis with null or non-2xx responses and creates
     * notifications for network administrators to synchronize the devices.
     *
     * @param responses Map of RaspberryPi to their HTTP response status strings.
     * @param action The action that was attempted (used in the notification message).
     */
    private void generateErrorNotifications(Map<RaspberryPi, String> responses, String action, Long responsibleUserId) {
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
            entityNotificationService.save(notification, responsibleUserId);
        }
    }

    /**
     * Sends a POST request to the specified URL for the given RaspberryPi and
     * records the HTTP status response in the provided responses map.
     *
     * @param raspberryPi The RaspberryPi to send the request to.
     * @param url The URL template for the request, with placeholders for IP and port.
     * @param responses The map collecting responses, keyed by RaspberryPi.
     */
    private void sendTowardsRaspberryPi(RaspberryPi raspberryPi, String url, Map<RaspberryPi, String> responses) {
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

    /**
     * Sends requests to all RaspberryPis in the given cluster using the specified URL template,
     * collecting all their responses.
     *
     * @param cluster The cluster whose RaspberryPis will receive the request.
     * @param url The URL template for the request, with placeholders for IP and port.
     * @return A map of RaspberryPi to their HTTP response status strings.
     */
    private Map<RaspberryPi, String> send(Cluster cluster, String url) {
        Map<RaspberryPi, String> responses = new HashMap<>();
        cluster.getRaspberryPis().forEach(
                raspberryPi -> {
                    sendTowardsRaspberryPi(raspberryPi, url, responses);
                }
        );
        return responses;
    }


    /**
     * Sends a request to a single RaspberryPi using the specified URL template
     * and collects its response.
     *
     * @param raspberryPi The RaspberryPi to send the request to.
     * @param url The URL template for the request, with placeholders for IP and port.
     * @return A map of the single RaspberryPi to its HTTP response status string.
     */
    private Map<RaspberryPi, String> send(RaspberryPi raspberryPi, String url) {
        Map<RaspberryPi, String> responses = new HashMap<>();
        sendTowardsRaspberryPi(raspberryPi, url, responses);
        return responses;
    }
}
