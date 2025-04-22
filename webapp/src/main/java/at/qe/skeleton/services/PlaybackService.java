package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlaybackService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final CommonService commonService;

    @Autowired
    public PlaybackService(CommonService commonService) {
        this.commonService = commonService;
    }

    public List<String> startPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.START);
    }

    public List<String> stopPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.STOP);
    }

    public List<String> skipPlayback(Long id) {
        return playbackRequest(id, PlaybackAction.SKIP);
    }

    public List<String> playbackRequest(Long id, PlaybackAction action) {
        List<String> conflicts = new ArrayList<>();
        String url = "http://%s:5000/playback/" + action.toString().toLowerCase();
        Cluster cluster = commonService.loadCluster(id);

        for (RaspberryPi raspberryPi : cluster.getRaspberryPis()) {
            String response = restTemplate.postForObject(url.formatted(raspberryPi.getIpAddress()), raspberryPi, String.class);
            if (response != null && response.startsWith("2")) {
                continue;
            }
            conflicts.add(response);
        }
        return conflicts;
    }
}
