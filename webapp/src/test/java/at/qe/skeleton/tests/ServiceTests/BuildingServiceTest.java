package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class BuildingServiceTest {
    @Autowired
    BuildingService buildingService;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    BuildingRepository buildingRepository;

    @Autowired
    CommonService commonService;

    Building building;
    Building architectureBuilding;
    Room room1;
    Room room2;

    @BeforeEach
    public void beforeEach() {
        building = new Building();
        building.setName("TestBuilding");
        architectureBuilding = new Building();
        architectureBuilding.setName("ArchitectureBuilding");
        buildingRepository.save(building);
        buildingRepository.save(architectureBuilding);

        room1 = new Room();
        room1.setName("Room1");
        room2 = new Room();
        room2.setName("Room2");
        room1.setBuilding(architectureBuilding);
        room2.setBuilding(architectureBuilding);
        roomRepository.save(room1);
        roomRepository.save(room2);

        architectureBuilding.setRooms(new HashSet<>(Set.of(room1, room2)) {
        });
        buildingRepository.save(architectureBuilding);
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
        assertEquals(buildingRepository.findAll(), buildingService.findAll());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void loadBuildingFailure() {
        assertThrows(EntityNotFoundException.class, () -> commonService.loadBuilding(500L));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void createBuildingSuccess() {
        assertEquals(building, buildingService.save(building));
        assertTrue(buildingRepository.findAll().contains(building));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void createBuildingFailure() {
        buildingRepository.save(building);

        Building newBuilding = new Building();
        newBuilding.setName("TestBuilding");

        assertThrows(DataIntegrityViolationException.class, () -> buildingService.save(newBuilding));
    }

    @Transactional
    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void updateBuildingSuccess() {
        buildingService.save(building);
        Building updatedBuilding = new Building();
        updatedBuilding.setId(building.getId());
        updatedBuilding.setName(building.getName());
        updatedBuilding.setName("Hello World");
        updatedBuilding.setRooms(new HashSet<>(Set.of(room1, room2)));
        assertDoesNotThrow(() -> buildingService.save(updatedBuilding));
        assertTrue(buildingRepository.findByName("Hello World").isPresent());
        assertTrue(buildingRepository.findByName("ArchitectureBuilding").get().getRooms().isEmpty());
        assertEquals(Set.of(room1, room2), buildingRepository.findByName("Hello World").get().getRooms());

        room1 = commonService.loadRoom(room1.getId());
        room2 = commonService.loadRoom(room2.getId());
        assertEquals(buildingRepository.findByName("Hello World").get(), room1.getBuilding());
        assertEquals(buildingRepository.findByName("Hello World").get(), room2.getBuilding());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void deleteBuildingSuccess() {
        buildingRepository.save(building);
        buildingService.deleteBuilding(building);
        assertTrue(buildingRepository.findByName(building.getName()).isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = "NET_USER")
    public void testGetAllVisibleBuildings() {
        assertEquals(new HashSet<>(), buildingService.getAllVisibleBuildings());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllVisibleBuildingsAdmin() {
        assertEquals(Set.of(architectureBuilding, building), buildingService.getAllVisibleBuildings());
    }


}
