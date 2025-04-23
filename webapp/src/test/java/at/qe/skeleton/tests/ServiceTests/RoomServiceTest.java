package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import jakarta.transaction.Transactional;
import org.apache.catalina.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    SensorStationRepository sensorStationRepository;

    Building viktorFranzHessHaus;
    Building architekturGebaude;
    Cluster viktorFranzHessCluster;
    Cluster architekturGebaudeCluster;

    @BeforeEach
    public void beforeEach() {
        viktorFranzHessHaus = buildingRepository.findByName("Viktor-Franz-Hess-Haus").get();
        viktorFranzHessCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        architekturGebaudeCluster = clusterRepository.findByName("Architektur-Cluster").get();
        architekturGebaude = buildingRepository.findByName("Architektur-Gebäude").get();
    }


    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFindAll() {
        assertEquals(roomService.findAll(), roomRepository.findAll());
    }

    @Transactional
    @Test
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testCreateSuccess() {
        Room room = new Room();
        room.setName("test");
        room.setBuilding(viktorFranzHessHaus);
        room.setCluster(viktorFranzHessCluster);
        assertDoesNotThrow(() -> roomService.save(room));
        assertTrue(roomRepository.findByName("test").isPresent());
        assertTrue(viktorFranzHessCluster.getRooms().contains(room));
        assertTrue(viktorFranzHessHaus.getRooms().contains(room));
    }


    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testCreateFailure() {
        Room room = new Room();
        room.setName("test");
        room.setBuilding(architekturGebaude);
        room.setCluster(architekturGebaudeCluster);
        SecurityException e = assertThrows(SecurityException.class, () -> roomService.save(room));
        assertEquals("User user1 is not authorized to create this room", e.getMessage());
        room.setCluster(viktorFranzHessCluster);
        e = assertThrows(SecurityException.class, () -> roomService.save(room));
        assertEquals("User user1 is not authorized to load this building", e.getMessage());
        assertFalse(architekturGebaude.getRooms().contains(room));
        assertFalse(architekturGebaudeCluster.getRooms().contains(room));
        assertFalse(viktorFranzHessCluster.getRooms().contains(room));
    }


    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testUpdateSuccess() {
        Room hsa = roomRepository.findByName("HSA").get();
        hsa.setName("HSA_Updated");
        hsa.setBuilding(architekturGebaude);
        hsa.setCluster(architekturGebaudeCluster);
        assertDoesNotThrow(() -> roomService.save(hsa));
        Room updatedHSA = roomRepository.findByName("HSA_Updated").get();
        assertFalse(viktorFranzHessHaus.getRooms().contains(updatedHSA));
        assertFalse(viktorFranzHessCluster.getRooms().contains(updatedHSA));
        assertTrue(architekturGebaude.getRooms().contains(updatedHSA));
        assertTrue(architekturGebaudeCluster.getRooms().contains(updatedHSA));
        assertEquals("HSA_Updated", updatedHSA.getName());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteSuccess() {
        Room hsa = roomRepository.findByName("HSA").get();
        Collection<Speaker> speakers = hsa.getSpeakers();
        Collection<SensorStation> sensorStations = hsa.getSensorStations();
        assertDoesNotThrow(() -> roomService.deleteRoom(hsa));
        assertFalse(viktorFranzHessHaus.getRooms().contains(hsa));
        assertFalse(viktorFranzHessCluster.getRooms().contains(hsa));
        speakers.forEach(speaker -> {
            assertTrue(speakerRepository.findById(speaker.getId()).isEmpty());
        });
        sensorStations.forEach(sensorStation -> {
            assertTrue(sensorStationRepository.findById(sensorStation.getId()).isEmpty());
        });
    }

}
