package at.qe.skeleton.tests.serviceTests;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.services.BuildingService;
import jakarta.transaction.Transactional;
import lombok.With;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BuildingServiceTest {
    @Autowired
    BuildingService buildingService;

    @Autowired
    BuildingRepository buildingRepository;

    Building building;

    @BeforeEach
    public void beforeEach() {
        building = new Building();
        building.setName("TestBuilding");
    }

    @AfterEach
    public void afterEach() {
        Collection<Building> buildings = buildingRepository.findAll();
        buildings.forEach(b -> buildingRepository.delete(b));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void findAllSuccess(){
        buildingRepository.save(building);
        assertEquals(List.of(building), buildingService.findAll());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void findAllFailure(){
        assertThrows(ResponseStatusException.class, () -> buildingService.findAll());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void loadBuildingSuccess() {
        buildingRepository.save(building);
        assertEquals(building, buildingService.loadBuilding(buildingRepository.findAll().getFirst().getId()));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void loadBuildingFailure() {
        assertThrows(ResponseStatusException.class, () -> buildingService.loadBuilding(12L));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void createBuildingSuccess() {
        assertEquals(building, buildingService.save(building));
        assertEquals(building, buildingRepository.findAll().getFirst());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void createBuildingFailure() {
        buildingRepository.save(building);

        Building newBuilding = new Building();
        newBuilding.setName("TestBuilding");

        assertThrows(ResponseStatusException.class, () -> buildingService.save(newBuilding));
    }

    @Transactional
    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void updateBuildingSuccess() {
        buildingService.save(building);

        Building updatedBuilding = new Building();
        updatedBuilding.setId(buildingRepository.findAll().getFirst().getId());
        updatedBuilding.setName("TestBuilding");
        buildingService.save(updatedBuilding);
        assertEquals(updatedBuilding.getName(), buildingRepository.findAll().getFirst().getName());

        updatedBuilding.setName("TestBuilding2");
        buildingService.save(updatedBuilding);
        assertEquals(updatedBuilding.getName(), buildingRepository.findAll().getFirst().getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void deleteBuildingSuccess() {
        buildingRepository.save(building);
        buildingService.deleteBuilding(buildingRepository.findAll().getFirst());
        assertTrue(buildingRepository.findAll().isEmpty());
    }


}
