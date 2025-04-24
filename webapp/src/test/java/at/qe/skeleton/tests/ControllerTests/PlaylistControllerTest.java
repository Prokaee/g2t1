package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.PlaylistVisibility;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class PlaylistControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    private PlaylistService playlistService;

    @MockitoBean
    private PlaylistMapper playlistMapper;

    @MockitoBean
    private PlaylistCreateMapper playlistCreateMapper;

    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllPlaylists() throws Exception {
        Long id = 1L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setTitle(title);
        Set<Playlist> playlists = Set.of(playlist);

        Mockito
                .when(playlistService.getAllPlaylists())
                .thenReturn(playlists);
        Mockito
                .when(playlistMapper.mapTo(Mockito.any(Playlist.class)))
                .thenReturn(
                        new PlaylistDTO(
                                id,
                                null,
                                Set.of(),
                                title,
                                PlaylistVisibility.PRIVATE
                        )
                );

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/playlist"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value(title));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetPlaylist() throws Exception {
        Long id = 1L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setTitle(title);

        Mockito
                .when(commonService.loadPlaylist(1L))
                .thenReturn(playlist);
        Mockito
                .when(playlistMapper.mapTo(Mockito.any(Playlist.class)))
                .thenReturn(
                        new PlaylistDTO(
                                id,
                                null,
                                Set.of(),
                                title,
                                PlaylistVisibility.PRIVATE
                        )
                );

        mockMvc.perform(MockMvcRequestBuilders.get("/api/playlist/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value(title));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testCreatePlaylist() throws Exception {
        Long id = 1L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setTitle(title);

        PlaylistCreateDTO request = new PlaylistCreateDTO(
                Set.of(),
                title,
                PlaylistVisibility.PRIVATE
        );

        String json = objectMapper.writeValueAsString(request);

        Mockito
                .when(playlistService.savePlaylist(playlist))
                .thenReturn(playlist);

        Mockito
                .when(playlistMapper.mapTo(Mockito.any(Playlist.class)))
                .thenReturn(
                        new PlaylistDTO(
                                id,
                                null,
                                Set.of(),
                                title,
                                PlaylistVisibility.PRIVATE
                        )
                );
        Mockito
                .when(playlistCreateMapper.mapFrom(Mockito.any(PlaylistCreateDTO.class)))
                .thenReturn(playlist);

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/api/playlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value(title));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdatePlaylist() throws Exception {
        Long id = 1L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setTitle(title);

        PlaylistDTO request = new PlaylistDTO(
                id,
                null,
                Set.of(),
                title,
                PlaylistVisibility.PRIVATE
        );

        String json = objectMapper.writeValueAsString(request);

        Mockito
                .when(playlistService.savePlaylist(playlist))
                .thenReturn(playlist);

        Mockito
                .when(playlistMapper.mapTo(Mockito.any(Playlist.class)))
                .thenReturn(
                        new PlaylistDTO(
                                id,
                                null,
                                Set.of(),
                                title,
                                PlaylistVisibility.PRIVATE
                        )
                );
        Mockito
                .when(playlistMapper.mapFrom(Mockito.any(PlaylistDTO.class)))
                .thenReturn(playlist);

        mockMvc.perform(MockMvcRequestBuilders
                        .patch("/api/playlist/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value(title));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdatePlaylistBadRequest() throws Exception {
        Long notMatchingId = 10000L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(notMatchingId);
        playlist.setTitle(title);

        PlaylistDTO request = new PlaylistDTO(
                notMatchingId,
                null,
                Set.of(),
                title,
                PlaylistVisibility.PRIVATE
        );

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(MockMvcRequestBuilders
                        .patch("/api/playlist/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeletePlaylist() throws Exception {
        Long id = 1L;
        String title = "Technik Sounds";
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setTitle(title);

        Mockito
                .doNothing()
                .when(playlistService).deletePlaylist(Mockito.any(Playlist.class));

        Mockito
                .when(commonService.loadPlaylist(1L))
                .thenReturn(playlist);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/playlist/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }
}
