package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.SensorStationService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SensorStationServiceTest {

    @Autowired
    EntityManager entityManager;
    @Autowired
    BuildingRepository buildingRepository;

    @Autowired
    ClusterRepository clusterRepository;

    @Autowired
    SensorStationRepository sensorStationRepository;

    @Autowired
    private SensorStationService sensorStationService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SpeakerRepository speakerRepository;


    Building viktorFranzHessHaus;
    Building architekturGebaude;
    Cluster viktorFranzHessCluster;
    Cluster architekturGebaudeCluster;
    RaspberryPi raspberryPiViktor;
    RaspberryPi raspberryPiArchitektur;


    @BeforeEach
    public void beforeEach() {
        viktorFranzHessHaus = buildingRepository.findByName("Viktor-Franz-Hess-Haus").get();
        viktorFranzHessCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        architekturGebaudeCluster = clusterRepository.findByName("Architektur-Cluster").get();
        architekturGebaude = buildingRepository.findByName("Architektur-Gebäude").get();
        raspberryPiViktor = viktorFranzHessCluster.getRaspberryPis().stream().toList().getFirst();
        raspberryPiArchitektur = architekturGebaudeCluster.getRaspberryPis().stream().toList().getFirst();
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void findAll() {
        assertEquals(sensorStationRepository.findAll(), sensorStationService.findAll());
    }


    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void createSensorStationSuccess() {
        SensorStation sensorStation = new SensorStation();
        sensorStation.setRaspberryPi(raspberryPiViktor);
        sensorStation.setRoom(roomRepository.findByName("HSA").get());
        assertDoesNotThrow(() -> sensorStationService.saveSensorStation(sensorStation));
        assertTrue(sensorStationRepository.findAll().contains(sensorStation));
        assertTrue(raspberryPiViktor.getSensorStations().contains(sensorStation));
        assertTrue(roomRepository.findByName("HSA").get().getSensorStations().contains(sensorStation));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void createSensorStationFailureRaspberry(){
        Room hsa = roomRepository.findByName("HSA").get();
        SensorStation sensorStationHsa = hsa.getSensorStations().stream().findFirst().get();
        SensorStation updatedSensorStation = new SensorStation();
        updatedSensorStation.setId(sensorStationHsa.getId());
        updatedSensorStation.setRoom(sensorStationHsa.getRoom());
        updatedSensorStation.setRaspberryPi(raspberryPiArchitektur);
        SecurityException e = assertThrows(SecurityException.class, () -> sensorStationService.saveSensorStation(updatedSensorStation));
        assertEquals("User user1 is not authorized to load this raspberryPi", e.getMessage());
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void createSensorStationFailureRoom(){
        Room hsa = roomRepository.findByName("HSA").get();
        SensorStation sensorStationHsa = hsa.getSensorStations().stream().findFirst().get();
        SensorStation updatedSensorStation = new SensorStation();
        updatedSensorStation.setId(sensorStationHsa.getId());
        updatedSensorStation.setRoom(roomRepository.findByName("RR-14").get());
        updatedSensorStation.setRaspberryPi(sensorStationHsa.getRaspberryPi());
        SecurityException e = assertThrows(SecurityException.class, () -> sensorStationService.saveSensorStation(updatedSensorStation));
        assertEquals("User user1 is not authorized to load this room", e.getMessage());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void updateSensorStationSuccess() {
        Room hsa = roomRepository.findByName("HSA").get();
        SensorStation sensorStationHsa = hsa.getSensorStations().stream().findFirst().get();
        SensorStation updatedSensorStation = new SensorStation();
        updatedSensorStation.setId(sensorStationHsa.getId());
        updatedSensorStation.setRoom(roomRepository.findByName("RR-14").get());
        updatedSensorStation.setRaspberryPi(raspberryPiArchitektur);
        updatedSensorStation.setSpeakers(new HashSet<>(speakerRepository.findAll()));
        assertDoesNotThrow(() -> sensorStationService.saveSensorStation(updatedSensorStation));
        assertTrue(raspberryPiArchitektur.getSensorStations().contains(sensorStationHsa));
        assertTrue(roomRepository.findByName("RR-14").get().getSensorStations().contains(sensorStationHsa));
        assertFalse(raspberryPiViktor.getSensorStations().contains(sensorStationHsa));
        assertFalse(roomRepository.findByName("HSA").get().getSensorStations().contains(sensorStationHsa));
        assertEquals(new HashSet<>(speakerRepository.findAll()), sensorStationHsa.getSpeakers());
        speakerRepository.findAll().forEach(speaker -> {
            assertEquals(sensorStationHsa, speaker.getSensorStation());
        });
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void deleteSensorStationSuccess() {
        SensorStation sensorStation = raspberryPiViktor.getSensorStations().stream().findFirst().get();
        assertDoesNotThrow(() -> sensorStationService.deleteSensorStation(sensorStation));
        assertFalse(roomRepository.findByName("HSA").get().getSensorStations().contains(sensorStation));
        assertFalse(raspberryPiViktor.getSensorStations().contains(sensorStation));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void deleteSensorStationFailure() {
        SensorStation sensorStation = raspberryPiArchitektur.getSensorStations().stream().findFirst().get();
        SecurityException e = assertThrows(SecurityException.class, () -> sensorStationService.deleteSensorStation(sensorStation));
        assertEquals("User user1 is not authorized to create/delete this sensorStation", e.getMessage());
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testGetAllVisibleSensorStations() {
        Set<SensorStation> sensorStations = roomRepository.findByName("HSA").get().getSensorStations();
        sensorStations.addAll(roomRepository.findByName("HSB").get().getSensorStations());
        sensorStations.addAll(roomRepository.findByName("Gr-HS").get().getSensorStations());
        assertEquals(sensorStations, sensorStationService.getAllVisibleSensorStations());
    }
}
