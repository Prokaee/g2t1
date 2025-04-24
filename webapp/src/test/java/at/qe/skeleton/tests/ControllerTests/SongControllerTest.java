package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.SongService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class SongControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SongService songService;

    @MockitoBean
    private SongMapper songMapper;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllSongs() throws Exception {

        Song song1 = new Song();
        song1.setId(1L);
        song1.setTitle("Song 1");
        song1.setArtist("Artist 1");
        song1.setSeconds(200);

        Song song2 = new Song();
        song2.setId(2L);
        song2.setTitle("Song 2");
        song2.setArtist("Artist 2");
        song2.setSeconds(220);

        Mockito
                .when(songService.getAllSongs())
                .thenReturn(Set.of(song1, song2));

        Mockito
                .when(songMapper.mapTo(song1))
                .thenReturn(
                        new SongDTO(
                                1L,
                                Set.of(),
                                "Song 1",
                                "Artist 1",
                                200
                        )
                );

        Mockito
                .when(songMapper.mapTo(song2))
                .thenReturn(
                        new SongDTO(
                                2L,
                                Set.of(),
                                "Song 2",
                                "Artist 2",
                                220
                        )
                );

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/song"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$[1].id").value(2));
    }

}
