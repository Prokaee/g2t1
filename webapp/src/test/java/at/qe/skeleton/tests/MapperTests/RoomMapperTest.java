package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomCreateMapper;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class RoomMapperTest {
    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomCreateMapper roomCreateMapper;

    @Autowired
    private RoomService roomService;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Room room = commonService.loadRoom(1L);

        RoomDTO dto = roomMapper.mapTo(room);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, room.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        RoomDTO roomDTO = new RoomDTO(
                existingId,
                "Existing Room",
                true,
                LocalTime.of(0, 0, 0),
                LocalTime.of(0, 0, 0),
                1L,
                1L,
                Set.of(),
                Set.of(),
                false,
                Duration.ZERO,
                true,
                LocalTime.of(0, 0, 0)
        );

        Room room = roomMapper.mapFrom(roomDTO);

        Assertions.assertNotNull(room);
        Assertions.assertEquals(existingId, room.getId());
        Assertions.assertEquals(Set.of(), room.getSensorStations());
        Assertions.assertEquals(Set.of(), room.getSpeakers());
        Assertions.assertEquals(1L, room.getCluster().getId());
        Assertions.assertEquals(1L, room.getBuilding().getId());
        Assertions.assertFalse(room.isEcoModeEnabled());
        Assertions.assertTrue(room.isTimedPlaybackEnabled());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        RoomDTO roomDTO = new RoomDTO(
                null,
                "A brand new Room",
                true,
                LocalTime.of(0, 0, 0),
                LocalTime.of(0, 0, 0),
                1L,
                1L,
                Set.of(),
                Set.of(),
                true,
                Duration.ZERO,
                false,
                LocalTime.of(0, 0, 0)
        );

        Room room = roomMapper.mapFrom(roomDTO);

        Assertions.assertNotNull(room);
        Assertions.assertNull(room.getId());
        Assertions.assertEquals(Set.of(), room.getSensorStations());
        Assertions.assertEquals(Set.of(), room.getSpeakers());
        Assertions.assertEquals(1L, room.getCluster().getId());
        Assertions.assertEquals(1L, room.getBuilding().getId());
        Assertions.assertTrue(room.isEcoModeEnabled());
        Assertions.assertFalse(room.isTimedPlaybackEnabled());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> roomCreateMapper.mapTo(new Room())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> roomCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        RoomCreateDTO roomCreateDTO = new RoomCreateDTO(
                "Existing Room",
                1L,
                1L
        );

        Room room = roomCreateMapper.mapFrom(roomCreateDTO);

        Assertions.assertNotNull(room);
        Assertions.assertNull(room.getId());
        Assertions.assertEquals(Set.of(), room.getSensorStations());
        Assertions.assertEquals(Set.of(), room.getSpeakers());
        Assertions.assertEquals(1L, room.getCluster().getId());
        Assertions.assertEquals(1L, room.getBuilding().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        RoomCreateDTO roomCreateDTO = new RoomCreateDTO(
                "A brand new Room",
                1L,
                1L
        );

        Room room = roomCreateMapper.mapFrom(roomCreateDTO);


        Assertions.assertNotNull(room);
        Assertions.assertNull(room.getId());
        Assertions.assertEquals(1L, room.getCluster().getId());
        Assertions.assertEquals(Set.of(), room.getSensorStations());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        RoomDTO roomDTO = new RoomDTO(
                nonExistingId,
                "A brand new Room",
                true,
                LocalTime.of(0, 0, 0),
                LocalTime.of(0, 0, 0),
                1L,
                1L,
                Set.of(),
                Set.of(),
                false,
                Duration.ZERO,
                false,
                LocalTime.of(0, 0, 0)
        );


        Assertions.assertThrows(
                EntityNotFoundException.class, () -> roomMapper.mapFrom(roomDTO)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDTOCollectionMapping() {
        Room room = commonService.loadRoom(1L);
        int sensorStations = room.getSensorStations().size();
        int speakers = room.getSpeakers().size();

        RoomDTO dto = roomMapper.mapTo(room);
        int dtoSensorStations = dto.sensorStations().size();
        int dtoSpeakers = dto.speakers().size();

        room = roomMapper.mapFrom(dto);
        int reconstructedSensorStations = room.getSensorStations().size();
        int reconstructedSpeakers = room.getSpeakers().size();

        Assertions.assertEquals(sensorStations, dtoSensorStations);
        Assertions.assertEquals(sensorStations, reconstructedSensorStations);
        Assertions.assertEquals(speakers, dtoSpeakers);
        Assertions.assertEquals(speakers, reconstructedSpeakers);
    }
}