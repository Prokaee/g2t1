package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.mappers.BuildingCreateMapper;
import at.qe.skeleton.mappers.BuildingMapper;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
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
public class BuildingMapperTest {
    @Autowired
    private BuildingMapper buildingMapper;

    @Autowired
    private BuildingCreateMapper buildingCreateMapper;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Building building = commonService.loadBuilding(1L);

        BuildingDTO dto = buildingMapper.mapTo(building);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals("Viktor-Franz-Hess-Haus", dto.name());
        Assertions.assertEquals(1L, building.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        BuildingDTO buildingDTO = new BuildingDTO(
                existingId,
                "Existing Building",
                Set.of()
        );

        Building building = buildingMapper.mapFrom(buildingDTO);

        Assertions.assertNotNull(building);
        Assertions.assertEquals(existingId, building.getId());
        Assertions.assertEquals(Set.of(), building.getRooms());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        BuildingDTO buildingDTO = new BuildingDTO(
                null,
                "A brand new building",
                Set.of()
        );

        Building building = buildingMapper.mapFrom(buildingDTO);

        Assertions.assertNotNull(building);
        Assertions.assertNull(building.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> buildingCreateMapper.mapTo(new Building())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> buildingCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        BuildingCreateDTO buildingCreateDTO = new BuildingCreateDTO(
                "new building"
        );

        Building building = buildingCreateMapper.mapFrom(buildingCreateDTO);

        Assertions.assertNotNull(building);
        Assertions.assertNull(building.getId());
        Assertions.assertEquals(Set.of(), building.getRooms());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        BuildingCreateDTO buildingCreateDTO = new BuildingCreateDTO(
                "A brand new building"
        );

        Building building = buildingCreateMapper.mapFrom(buildingCreateDTO);

        Assertions.assertNotNull(building);
        Assertions.assertNull(building.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        BuildingDTO buildingDTO = new BuildingDTO(
                nonExistingId,
                "An unknown Building",
                Set.of()
        );

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> buildingMapper.mapFrom(buildingDTO)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDTOCollectionMapping() {
        Building building = commonService.loadBuilding(1L);
        int rooms = building.getRooms().size();

        BuildingDTO dto = buildingMapper.mapTo(building);
        int dtoRooms = dto.rooms().size();

        building = buildingMapper.mapFrom(dto);
        int reconstructed_rooms = building.getRooms().size();

        Assertions.assertEquals(rooms, dtoRooms);
        Assertions.assertEquals(rooms, reconstructed_rooms);
    }
}
