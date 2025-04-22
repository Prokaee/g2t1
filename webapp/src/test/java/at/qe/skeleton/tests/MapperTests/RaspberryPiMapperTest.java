package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.mappers.RaspberryPiCreateMapper;
import at.qe.skeleton.mappers.RaspberryPiMapper;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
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
public class RaspberryPiMapperTest {
    @Autowired
    private RaspberryPiMapper raspberryPiMapper;

    @Autowired
    private RaspberryPiCreateMapper raspberryPiCreateMapper;

    @Autowired
    private RaspberryPiService raspberryPiService;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(1L);

        RaspberryPiDTO dto = raspberryPiMapper.mapTo(raspberryPi);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, raspberryPi.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        RaspberryPiDTO raspberryPiDTO = new RaspberryPiDTO(
                existingId,
                1L,
                Set.of()
        );

        RaspberryPi raspberryPi = raspberryPiMapper.mapFrom(raspberryPiDTO);

        Assertions.assertNotNull(raspberryPi);
        Assertions.assertEquals(existingId, raspberryPi.getId());
        Assertions.assertEquals(Set.of(), raspberryPi.getSensorStations());
        Assertions.assertEquals(1L, raspberryPi.getCluster().getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        RaspberryPiDTO raspberryPiDTO = new RaspberryPiDTO(
                null,
                1L,
                Set.of()
        );

        RaspberryPi raspberryPi = raspberryPiMapper.mapFrom(raspberryPiDTO);

        Assertions.assertNotNull(raspberryPi);
        Assertions.assertNull(raspberryPi.getId());
        Assertions.assertEquals(1L, raspberryPi.getCluster().getId());
        Assertions.assertEquals(Set.of(), raspberryPi.getSensorStations());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> raspberryPiCreateMapper.mapTo(new RaspberryPi())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> raspberryPiCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        RaspberryPiCreateDTO raspberryPiCreateDTO = new RaspberryPiCreateDTO(
            1L
        );

        RaspberryPi raspberryPi = raspberryPiCreateMapper.mapFrom(raspberryPiCreateDTO);

        Assertions.assertNotNull(raspberryPi);
        Assertions.assertNull(raspberryPi.getId());
        Assertions.assertEquals(1L, raspberryPi.getCluster().getId());
        Assertions.assertEquals(Set.of(), raspberryPi.getSensorStations());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        RaspberryPiCreateDTO raspberryPiCreateDTO = new RaspberryPiCreateDTO(
                1L
        );

        RaspberryPi raspberryPi = raspberryPiCreateMapper.mapFrom(raspberryPiCreateDTO);


        Assertions.assertNotNull(raspberryPi);
        Assertions.assertNull(raspberryPi.getId());
        Assertions.assertEquals(1L, raspberryPi.getCluster().getId());
        Assertions.assertEquals(Set.of(), raspberryPi.getSensorStations());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        RaspberryPiDTO raspberryPiDTO = new RaspberryPiDTO(
                nonExistingId,
                1L,
                Set.of()
        );


        Assertions.assertThrows(
                EntityNotFoundException.class, () -> raspberryPiMapper.mapFrom(raspberryPiDTO)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDTOCollectionMapping() {
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(1L);
        int sensorStations = raspberryPi.getSensorStations().size();

        RaspberryPiDTO dto = raspberryPiMapper.mapTo(raspberryPi);
        int dtoSensorStations = dto.sensorStations().size();

        raspberryPi = raspberryPiMapper.mapFrom(dto);
        int reconstructedSensorStations = raspberryPi.getSensorStations().size();

        Assertions.assertEquals(sensorStations, dtoSensorStations);
        Assertions.assertEquals(sensorStations, reconstructedSensorStations);
    }
}