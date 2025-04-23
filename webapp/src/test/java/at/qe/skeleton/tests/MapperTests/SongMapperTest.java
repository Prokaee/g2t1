package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Optional;
import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SongMapperTest {
    @Autowired
    private SongMapper songMapper;

    @Autowired
    private SongService songService;

    @Autowired
    private CommonService commonService;

    @MockitoBean
    private SongRepository songRepository;

    private final Long nonExistingId = 3000L;
    private final Long existingId = 1L;

    @BeforeEach
    public void setup() {
        Song song = new Song();
        song.setArtist("Someone");
        song.setTitle("Song");
        song.setId(1L);
        Mockito.when(songRepository.findById(null)).thenThrow(IllegalArgumentException.class);
        Mockito.when(songRepository.findById(Mockito.eq(existingId))).thenReturn(Optional.of(song));
        Mockito.when(songRepository.findById(Mockito.eq(nonExistingId))).thenReturn(Optional.empty());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Song song = commonService.loadSong(1L);

        SongDTO dto = songMapper.mapTo(song);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, song.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        SongDTO songDTO = new SongDTO(
                existingId,
                Set.of(),
                "Song",
                "Someone",
                180
        );

        Song song = songMapper.mapFrom(songDTO);

        Assertions.assertNotNull(song);
        Assertions.assertEquals(existingId, song.getId());
        Assertions.assertEquals(Set.of(), song.getPlaylists());
        Assertions.assertEquals("Song", song.getTitle());
        Assertions.assertEquals("Someone", song.getArtist());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        SongDTO songDTO = new SongDTO(
                null,
                Set.of(),
                "Song",
                "Someone",
                180
        );

        Song song = songMapper.mapFrom(songDTO);

        Assertions.assertNotNull(songDTO);
        Assertions.assertNull(songDTO.id());
        Assertions.assertEquals(Set.of(), song.getPlaylists());
        Assertions.assertEquals("Song", song.getTitle());
        Assertions.assertEquals("Someone", song.getArtist());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        SongDTO songDTO = new SongDTO(
                nonExistingId,
                Set.of(),
                "Song",
                "Someone",
                180
        );

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> songMapper.mapFrom(songDTO)
        );
    }
}