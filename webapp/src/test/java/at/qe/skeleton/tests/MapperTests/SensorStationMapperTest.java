package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.mappers.SensorStationCreateMapper;
import at.qe.skeleton.mappers.SensorStationMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SensorStationService;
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
public class SensorStationMapperTest {
    @Autowired
    private SensorStationMapper sensorStationMapper;

    @Autowired
    private SensorStationCreateMapper sensorStationCreateMapper;

    @Autowired
    private SensorStationService sensorStationService;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        SensorStation sensorStation = commonService.loadSensorStation(1L);

        SensorStationDTO dto = sensorStationMapper.mapTo(sensorStation);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, sensorStation.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        SensorStationDTO sensorStationDTO = new SensorStationDTO(
                existingId,
                1L,
                1L
        );

        SensorStation sensorStation = sensorStationMapper.mapFrom(sensorStationDTO);

        Assertions.assertNotNull(sensorStation);
        Assertions.assertEquals(existingId, sensorStation.getId());
        Assertions.assertEquals(1L, sensorStation.getRoom().getId());
        Assertions.assertEquals(1L, sensorStation.getRaspberryPi().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        SensorStationDTO sensorStationDTO = new SensorStationDTO(
                null,
                1L,
                1L
        );

        SensorStation sensorStation = sensorStationMapper.mapFrom(sensorStationDTO);

        Assertions.assertNotNull(sensorStation);
        Assertions.assertNull(sensorStation.getId());
        Assertions.assertEquals(1L, sensorStation.getRoom().getId());
        Assertions.assertEquals(1L, sensorStation.getRaspberryPi().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> sensorStationCreateMapper.mapTo(new SensorStation())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> sensorStationCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        SensorStationCreateDTO sensorStationCreateDTO = new SensorStationCreateDTO(
                1L,
                1L
        );

        SensorStation sensorStation = sensorStationCreateMapper.mapFrom(sensorStationCreateDTO);

        Assertions.assertNotNull(sensorStation);
        Assertions.assertNull(sensorStation.getId());
        Assertions.assertEquals(1L, sensorStation.getRoom().getId());
        Assertions.assertEquals(1L, sensorStation.getRaspberryPi().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        SensorStationCreateDTO sensorStationCreateDTO = new SensorStationCreateDTO(
                1L,
                1L
        );

        SensorStation sensorStation = sensorStationCreateMapper.mapFrom(sensorStationCreateDTO);


        Assertions.assertNotNull(sensorStation);
        Assertions.assertNull(sensorStation.getId());
        Assertions.assertEquals(1L, sensorStation.getRoom().getId());
        Assertions.assertEquals(1L, sensorStation.getRaspberryPi().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        SensorStationDTO sensorStationDTO = new SensorStationDTO(
                nonExistingId,
                1L,
                1L
        );


        Assertions.assertThrows(
                EntityNotFoundException.class, () -> sensorStationMapper.mapFrom(sensorStationDTO)
        );
    }
}