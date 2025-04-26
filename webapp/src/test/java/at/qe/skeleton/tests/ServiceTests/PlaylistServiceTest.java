package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.PlaylistVisibility;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import io.jsonwebtoken.lang.Assert;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.AssertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest()
@WebAppConfiguration
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class PlaylistServiceTest {

    @Autowired
    PlaylistService playlistService;

    @Autowired
    PlaylistRepository playlistRepository;

    @Autowired
    CommonService commonService;

    @BeforeEach
    public void setUp() {
        Userx admin = commonService.loadUser(1000L);
        Playlist playlist1 = new Playlist();
        playlist1.setTitle("Tiroler Volksmusik");
        playlist1.setVisibility(PlaylistVisibility.PUBLIC);
        playlist1.setCreatedBy(admin);

        Playlist playlist2 = new Playlist();
        playlist2.setTitle("Fahrstuhl-Musik");
        playlist2.setVisibility(PlaylistVisibility.INTERN);
        playlist2.setCreatedBy(admin);

        Playlist playlist3 = new Playlist();
        playlist3.setTitle("Playlist #3");
        playlist3.setVisibility(PlaylistVisibility.PRIVATE);
        playlist3.setCreatedBy(admin);

        playlistRepository.save(playlist1);
        playlistRepository.save(playlist2);
        playlistRepository.save(playlist3);
    }

    @AfterEach
    public void tearDown() {
        playlistRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllPlaylists() {
        Set<Playlist> playlists = playlistService.getAllPlaylists();

        Assertions.assertEquals(3, playlists.size());
        Assertions.assertNotNull(playlists);
        for (Playlist playlist : playlists) {
            Assertions.assertNotNull(playlist.getId());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadPlaylist() {
        Set<Playlist> playlists = playlistService.getAllPlaylists();

        for (Playlist playlist : playlists) {
            Assertions.assertDoesNotThrow(
                    () -> commonService.loadPlaylist(playlist.getId())
            );
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadPlaylistExceptions() {
        playlistRepository.deleteAll();

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> commonService.loadPlaylist(5000L)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> commonService.loadPlaylist(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSavePlaylistCreate() {

        Playlist newPlaylist = new Playlist();
        newPlaylist.setTitle("Tiroler Volksmusik II.");
        newPlaylist.setVisibility(PlaylistVisibility.PRIVATE);

        playlistService.savePlaylist(newPlaylist);

        Assertions.assertNotNull(newPlaylist.getId());
        Assertions.assertNotNull(newPlaylist.getCreatedBy());
        Assertions.assertNotNull(newPlaylist.getUpdatedBy());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSavePlaylistUpdate() {
        Set<Playlist> playlists = playlistService.getAllPlaylists();
        for (Playlist playlist : playlists) {
            playlist.setTitle("Oogie Boogie");
            playlist.setVisibility(PlaylistVisibility.PUBLIC);
            playlistService.savePlaylist(playlist);
        }

        playlists = playlistService.getAllPlaylists();
        for (Playlist playlist : playlists) {
            Assertions.assertNotNull(playlist.getId());
            Assertions.assertNotNull(playlist.getUpdatedBy());
            Assertions.assertEquals("Oogie Boogie", playlist.getTitle());
            Assertions.assertEquals(PlaylistVisibility.PUBLIC, playlist.getVisibility());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSavePlaylistExceptions() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> playlistService.savePlaylist(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeletePlaylist() {
        Set<Playlist> playlists = playlistService.getAllPlaylists();

        for (Playlist playlist : playlists) {
            playlistService.deletePlaylist(playlist);
        }
        playlists = playlistService.getAllPlaylists();
        
        Assertions.assertEquals(0, playlists.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeletePlaylistException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> playlistService.deletePlaylist((Playlist) null)
        );


        Playlist playlistNullId = new Playlist();
        playlistNullId.setId(null);
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> playlistService.deletePlaylist(playlistNullId)
        );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFavorPlaylist() {
        Set<Playlist> playlists = playlistService.getAllPlaylists();
        playlists.forEach(playlist -> {
            Assertions.assertDoesNotThrow(() -> playlistService.favorPlaylist(playlist));
        });
        Userx admin = commonService.loadUser(1000L);
        Assertions.assertEquals(admin.getSavedPlaylists(), playlists);
        playlists.forEach(playlist -> {
            Assertions.assertTrue(playlist.getSavedByUsers().contains(admin));
        });
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDisfavorPlaylist() {
        Userx admin = commonService.loadUser(1000L);
        Set<Playlist> playlists = playlistService.getAllPlaylists();
        playlists.forEach(playlist -> {
            Assertions.assertDoesNotThrow(() -> playlistService.favorPlaylist(playlist));
        });
        playlists.forEach(playlist -> {
            Assertions.assertDoesNotThrow(() -> playlistService.disfavorPlaylist(playlist));
        });
        Assertions.assertTrue(admin.getSavedPlaylists().isEmpty());
        playlists.forEach(playlist -> {
            Assertions.assertFalse(playlist.getSavedByUsers().contains(admin));
        });
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testGetAllVisiblePlaylists(){
        Set<Playlist> playlists = playlistService.getAllVisiblePlaylists();
        Set<Playlist> visiblePlaylists = playlistService.getAllVisiblePlaylists();
        Assertions.assertEquals(1, visiblePlaylists.size());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void getAllFavorizedPlaylists(){
        Set<Playlist> playlists = playlistService.getAllFavorizedPlaylists();
        playlists.forEach(playlist -> {playlistService.favorPlaylist(playlist);});
        Assertions.assertEquals(playlists, playlistService.getAllFavorizedPlaylists());
    }
}