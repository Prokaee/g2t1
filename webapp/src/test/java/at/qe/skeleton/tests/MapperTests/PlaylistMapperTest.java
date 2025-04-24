package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.PlaylistVisibility;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class PlaylistMapperTest {
    @Autowired
    private PlaylistMapper playlistMapper;

    @Autowired
    private PlaylistCreateMapper playlistCreateMapper;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Playlist playlist = commonService.loadPlaylist(1L);

        PlaylistDTO dto = playlistMapper.mapTo(playlist);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals("playlist1", dto.title());
        Assertions.assertEquals(PlaylistVisibility.PRIVATE, dto.playlistVisibility());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        PlaylistDTO playlistDTO = new PlaylistDTO(
                existingId,
                3000L,
                Set.of(),
                "new playlist1",
                PlaylistVisibility.PRIVATE
        );

        Playlist playlist = playlistMapper.mapFrom(playlistDTO);

        Assertions.assertNotNull(playlist);
        Assertions.assertEquals(existingId, playlist.getId());
        Assertions.assertEquals(Set.of(), playlist.getSongs());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        PlaylistDTO playlistDTO = new PlaylistDTO(
                null,
                3000L,
                Set.of(),
                "A brand new playlist",
                PlaylistVisibility.PRIVATE
        );

        Playlist playlist = playlistMapper.mapFrom(playlistDTO);

        Assertions.assertNotNull(playlist);
        Assertions.assertNull(playlist.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> playlistCreateMapper.mapTo(new Playlist())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> playlistCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        PlaylistCreateDTO playlistCreateDTO = new PlaylistCreateDTO(
                Set.of(),
                "new playlist1",
                PlaylistVisibility.PRIVATE
        );

        Playlist playlist = playlistCreateMapper.mapFrom(playlistCreateDTO);

        Assertions.assertNotNull(playlist);
        Assertions.assertEquals(null, playlist.getId());
        Assertions.assertEquals(Set.of(), playlist.getSongs());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        PlaylistCreateDTO playlistCreateDTO = new PlaylistCreateDTO(
                Set.of(),
                "A brand new playlist",
                PlaylistVisibility.PRIVATE
        );

        Playlist playlist = playlistCreateMapper.mapFrom(playlistCreateDTO);

        Assertions.assertNotNull(playlist);
        Assertions.assertNull(playlist.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        PlaylistDTO playlistDTO = new PlaylistDTO(
                nonExistingId,
                3000L,
                Set.of(),
                "An unknown Playlist",
                PlaylistVisibility.PRIVATE
        );

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> playlistMapper.mapFrom(playlistDTO)
        );
    }
}
