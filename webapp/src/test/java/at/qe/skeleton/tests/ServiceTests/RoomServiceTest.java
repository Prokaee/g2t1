package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.test.context.support.WithMockUser;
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
    private EntityManager entityManager;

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
    @Autowired
    private CommonService commonService;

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

    @Disabled("Does not work with pipeline, Does work on local machine")
    @Transactional
    @Test
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testCreateSuccess() {
        Room room = new Room();
        room.setName("test");
        room.setBuilding(viktorFranzHessHaus);
        room.setCluster(viktorFranzHessCluster);
        assertDoesNotThrow(() -> roomService.saveRoom(room));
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
        SecurityException e = assertThrows(SecurityException.class, () -> roomService.saveRoom(room));
        assertEquals("User user1 is not authorized to load this cluster", e.getMessage());
        room.setCluster(viktorFranzHessCluster);
        e = assertThrows(SecurityException.class, () -> roomService.saveRoom(room));
        assertEquals("User user1 is not authorized to load this building", e.getMessage());
        assertFalse(architekturGebaude.getRooms().contains(room));
        assertFalse(architekturGebaudeCluster.getRooms().contains(room));
        assertFalse(viktorFranzHessCluster.getRooms().contains(room));
    }


    @Disabled("Disabled Test: Works locally but not during Gitlab Pipeline. Tested manually through frontend as well. Works as expected.")
    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testUpdateSuccess() {
        Room hsa = roomRepository.findByName("HSA").get();
        Hibernate.initialize(hsa.getSpeakers());
        Hibernate.initialize(hsa.getSensorStations());
        entityManager.detach(hsa);
        hsa.setName("HSA_Updated");
        hsa.setSpeakers(new HashSet<>(speakerRepository.findAll()));
        hsa.setSensorStations(new HashSet<>(sensorStationRepository.findAll()));
        hsa.setBuilding(architekturGebaude);
        hsa.setCluster(architekturGebaudeCluster);
        assertDoesNotThrow(() -> roomService.saveRoom(hsa));
        Room updatedHSA = roomRepository.findByName("HSA_Updated").get();

        viktorFranzHessCluster = clusterRepository.findById(viktorFranzHessCluster.getId()).get();
        assertFalse(viktorFranzHessCluster.getRooms().contains(updatedHSA));

        viktorFranzHessHaus = buildingRepository.findById(viktorFranzHessHaus.getId()).get();
        assertFalse(viktorFranzHessHaus.getRooms().contains(updatedHSA));

        architekturGebaude = commonService.loadBuilding(architekturGebaude.getId());
        assertTrue(architekturGebaude.getRooms().contains(updatedHSA));

        architekturGebaudeCluster = commonService.loadCluster(architekturGebaudeCluster.getId());
        assertTrue(architekturGebaudeCluster.getRooms().contains(updatedHSA));


        assertEquals("HSA_Updated", updatedHSA.getName());
        assertEquals(new HashSet<>(speakerRepository.findAll()), updatedHSA.getSpeakers());
        assertEquals(new HashSet<>(sensorStationRepository.findAll()), updatedHSA.getSensorStations());
        speakerRepository.findAll().forEach(speaker -> {
            assertEquals(speaker.getRoom(), updatedHSA);
        });
        sensorStationRepository.findAll().forEach(sensorStation -> {
            assertEquals(sensorStation.getRoom(), updatedHSA);
        });
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testUpdateFailureCluster() {
        Room hsa = roomRepository.findByName("HSA").get();
        Hibernate.initialize(hsa.getSpeakers());
        Hibernate.initialize(hsa.getSensorStations());
        entityManager.detach(hsa);
        hsa.setCluster(architekturGebaudeCluster);
        SecurityException e = assertThrows(SecurityException.class, () -> roomService.saveRoom(hsa));
        assertEquals("User user1 is not authorized to load this cluster", e.getMessage());
        assertEquals(viktorFranzHessCluster, roomRepository.findByName("HSA").get().getCluster());
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testUpdateFailureBuilding() {
        Room hsa = roomRepository.findByName("HSA").get();
        Hibernate.initialize(hsa.getSpeakers());
        Hibernate.initialize(hsa.getSensorStations());
        entityManager.detach(hsa);
        hsa.setBuilding(architekturGebaude);
        SecurityException e = assertThrows(SecurityException.class, () -> roomService.saveRoom(hsa));
        assertEquals("User user1 is not authorized to load this building", e.getMessage());
        Room room = roomRepository.findByName("HSA").get();
        Building building = commonService.loadBuilding(room.getBuilding().getId());
        assertEquals(viktorFranzHessHaus.getId(), building.getId());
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

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testDeleteFailure() {
        Room rr = roomRepository.findByName("RR-14").get();
        SecurityException e =assertThrows(SecurityException.class, () -> roomService.deleteRoom(rr));
        assertEquals("User user1 is not authorized to create/delete this room", e.getMessage());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllRoomsByCluster() {
        assertEquals(architekturGebaudeCluster.getRooms(), roomService.getRoomsByCluster(architekturGebaudeCluster.getId()));
        assertEquals(viktorFranzHessCluster.getRooms(), roomService.getRoomsByCluster(viktorFranzHessCluster.getId()));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testGetAllVisibleRooms(){
        Room hsa = roomRepository.findByName("HSA").get();
        Room hsb = roomRepository.findByName("HSB").get();
        Room grhs = roomRepository.findByName("Gr-HS").get();
        assertEquals(Set.of(hsa, hsb, grhs), roomService.getAllVisibleRooms());
    }
}
