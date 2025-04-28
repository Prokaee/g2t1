package at.qe.skeleton.tests.LoggerTests;

import at.qe.skeleton.monitors.interceptors.oldLogger;
import at.qe.skeleton.monitors.logger.LogService;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.PlaylistVisibility;
import at.qe.skeleton.services.PlaylistService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.List;
import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class LoggerTest {
    @Autowired
    private oldLogger oldLogger;
    @Autowired
    private LogService logService;
    @Autowired
    private PlaylistService playlistService;

    @BeforeEach
    public void setup() {
        playlistService.getAllPlaylists().forEach(playlist -> {playlistService.deletePlaylist(playlist);});

        Playlist playlist1 = new Playlist();
        playlist1.setTitle("Playlist #1");
        playlist1.setVisibility(PlaylistVisibility.PRIVATE);

        Playlist playlist2 = new Playlist();
        playlist2.setTitle("Playlist #2");
        playlist2.setVisibility(PlaylistVisibility.PUBLIC);

        playlistService.savePlaylist(playlist1);
        playlistService.savePlaylist(playlist2);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeletePlaylist() {
        Set<Playlist> playlists = Set.copyOf(playlistService.getAllPlaylists());
        for (Playlist playlist : playlists) {
            playlistService.deletePlaylist(playlist);
        }
        List<String> logs = logService.getLogs();
        Assertions.assertTrue(logs.stream().anyMatch(log -> log.contains("DELETED")));
    }
}
