package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaybackService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;


@SpringBootTest
@WebAppConfiguration
public class PlaybackServiceTest {
    @Autowired
    private PlaybackService playbackService;

    @MockitoBean
    private RestTemplate restTemplate;

    @Autowired
    private RaspberryPiRepository raspberryPiRepository;

    @MockitoBean
    private CommonService commonService;

    private Cluster cluster;
    private RaspberryPi raspberryPi;

    @BeforeEach
    public void setup() {
        raspberryPi = new RaspberryPi();
        cluster = new Cluster();
        cluster.setName("cluster");
        cluster.setId(1L);
        cluster.getRaspberryPis().add(raspberryPi);
        raspberryPi.setCluster(cluster);
        raspberryPi.setId(1L);

        Mockito
                .when(commonService.loadCluster(Mockito.any()))
                .thenReturn(cluster);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlayback() {
        Mockito
                .when(restTemplate.postForEntity(Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(ResponseEntity.ok().body("200"));

        Assertions.assertDoesNotThrow(() -> playbackService.startPlaybackDefault(cluster.getId()));
        Map<Long, String> map = playbackService.startPlaybackDefault(cluster.getId());
        Assertions.assertTrue(playbackService.startPlaybackDefault(cluster.getId()).values().stream()
                .allMatch(str -> str.startsWith("200")));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStopPlayback() {
        Mockito
                .when(restTemplate.postForEntity(Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(ResponseEntity.ok().body("200"));

        Assertions.assertDoesNotThrow(() -> playbackService.stopPlayback(cluster.getId()));
        Assertions.assertTrue(playbackService.stopPlayback(cluster.getId()).values().stream()
                .allMatch(str -> str.startsWith("200")));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSkipPlayback() {
        Mockito
                .when(restTemplate.postForEntity(Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(ResponseEntity.ok().body("200"));

        Assertions.assertDoesNotThrow(() -> playbackService.skipPlayback(cluster.getId()));
        Assertions.assertTrue(playbackService.skipPlayback(cluster.getId()).values().stream()
                .allMatch(str -> str.startsWith("200")));
    }
}
