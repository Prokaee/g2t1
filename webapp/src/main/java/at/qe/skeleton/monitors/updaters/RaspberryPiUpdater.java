package at.qe.skeleton.monitors.updaters;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.services.CommonService;
import org.aspectj.lang.JoinPoint;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class RaspberryPiUpdater implements Updater {
    private final static String PORT = "9000";
    private final CommonService commonService;
    private RestTemplate restTemplate;
    private final ClusterRepository clusterRepository;

    public RaspberryPiUpdater(CommonService commonService, ClusterRepository clusterRepository) {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        restTemplate.setRequestFactory(factory);
        this.commonService = commonService;
        this.clusterRepository = clusterRepository;
    }

    public void notifyPlaylistUpdate(JoinPoint joinPoint) {
        Playlist playlist = (Playlist) joinPoint.getArgs()[0];
        Set<Cluster> clustersWithPlaylist = new HashSet<>(clusterRepository.findAllByPlaylist1(playlist));
        clustersWithPlaylist.addAll(clusterRepository.findAllByPlaylist2(playlist));

        Map<RaspberryPi, String> responses = new HashMap<>();

        clustersWithPlaylist.forEach(cluster -> {
            responses.putAll(makeRequest(cluster, "http://%s:%s/notify/playlist/update"));
        });
        /*
            TODO: Leave Marker for Logging AOP to log success and failure of RaspberryPis using the 'responses' Map.
        */
    }

    public Map<RaspberryPi, String> makeRequest(Cluster cluster, String url) {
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
