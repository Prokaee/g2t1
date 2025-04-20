package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.mappers.SpeakerCreateMapper;
import at.qe.skeleton.mappers.SpeakerMapper;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SpeakerMapperTest {
    @Autowired
    private SpeakerMapper speakerMapper;

    @Autowired
    private SpeakerCreateMapper speakerCreateMapper;

    @Autowired
    private SpeakerService speakerService;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Speaker speaker = commonService.loadSpeaker(1L);
        speaker.setSensorStation(new SensorStation());
        SpeakerDTO dto = speakerMapper.mapTo(speaker);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, speaker.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        SpeakerDTO speakerDTO = new SpeakerDTO(
                existingId,
                1L,
                1L
        );

        Speaker speaker = speakerMapper.mapFrom(speakerDTO);

        Assertions.assertNotNull(speaker);
        Assertions.assertEquals(existingId, speaker.getId());
        Assertions.assertEquals(1L, speaker.getRoom().getId());
        Assertions.assertEquals(1L, speaker.getSensorStation().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        SpeakerDTO speakerDTO = new SpeakerDTO(
                null,
                1L,
                1L
        );

        Speaker speaker = speakerMapper.mapFrom(speakerDTO);

        Assertions.assertNotNull(speaker);
        Assertions.assertNull(speaker.getId());
        Assertions.assertEquals(1L, speaker.getRoom().getId());
        Assertions.assertEquals(1L, speaker.getSensorStation().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> speakerCreateMapper.mapTo(new Speaker())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> speakerCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        SpeakerCreateDTO speakerCreateDTO = new SpeakerCreateDTO(
                1L,
                1L
        );

        Speaker speaker = speakerCreateMapper.mapFrom(speakerCreateDTO);

        Assertions.assertNotNull(speaker);
        Assertions.assertNull(speaker.getId());
        Assertions.assertEquals(1L, speaker.getRoom().getId());
        Assertions.assertEquals(1L, speaker.getSensorStation().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        SpeakerCreateDTO speakerCreateDTO = new SpeakerCreateDTO(
                1L,
                1L
        );

        Speaker speaker = speakerCreateMapper.mapFrom(speakerCreateDTO);


        Assertions.assertNotNull(speaker);
        Assertions.assertNull(speaker.getId());
        Assertions.assertEquals(1L, speaker.getRoom().getId());
        Assertions.assertEquals(1L, speaker.getSensorStation().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        SpeakerDTO speakerDTO = new SpeakerDTO(
                nonExistingId,
                1L,
                1L
        );
        
        Assertions.assertThrows(
                EntityNotFoundException.class, () -> speakerMapper.mapFrom(speakerDTO)
        );
    }
}