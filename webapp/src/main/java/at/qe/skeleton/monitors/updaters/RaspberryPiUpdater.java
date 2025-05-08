package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.exceptions.BadReturnFromRaspberryPiException;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    public RaspberryPiUpdater(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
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
        handleReturnValues(responses);
    }

    @Async
    public CompletableFuture<Map<RaspberryPi, String>> handlePlaybackRequestDefault(Set<Cluster> clusters, String action) {
        Map<RaspberryPi, String> responses = new HashMap<>();

        clusters.parallelStream().forEach(cluster -> {
            responses.putAll(send(cluster, "http://%s:%s/playback/" + action));
        });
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

    private Map<RaspberryPi, String> send(Cluster cluster, String url) {
        Map<RaspberryPi, String> responses = new HashMap<>();
        cluster.getRaspberryPis().forEach(
                raspberryPi -> {
                    String ip = raspberryPi.getIpAddress();
                    String response;
                    try {
                        response = restTemplate.postForObject(url.formatted(ip, PORT), null, String.class);
                    } catch (Exception e) {
                        response = null;
                    }
                    responses.put(raspberryPi, response);
                }
        );
        return responses;
    }
}
