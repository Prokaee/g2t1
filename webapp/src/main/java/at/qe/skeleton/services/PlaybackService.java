package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlaybackService {
    private final RestTemplate restTemplate;
    private final CommonService commonService;

    @Autowired
    public PlaybackService(RestTemplate restTemplate, CommonService commonService) {
        this.restTemplate = restTemplate;
        this.commonService = commonService;
    }

    public Map<Long, String> startPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.START);
    }

    public Map<Long, String> stopPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.STOP);
    }

    public Map<Long, String> skipPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.SKIP);
    }

    public Map<Long, String> playbackRequest(Long id, PlaybackAction action) {
        Map<Long, String> conflicts = new HashMap<>();
        String url = "http://%s:9000/playback/" + action.toString().toLowerCase();
        Cluster cluster = commonService.loadCluster(id);

        for (RaspberryPi raspberryPi : cluster.getRaspberryPis()) {
            String response = restTemplate.postForObject(url.formatted(raspberryPi.getIpAddress()), raspberryPi, String.class);
            conflicts.put(id, response);
        }
        return conflicts;
    }
}
