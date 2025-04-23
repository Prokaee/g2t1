package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.SensorStationService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SensorStationServiceTest {

    @Autowired
    BuildingRepository buildingRepository;

    @Autowired
    ClusterRepository clusterRepository;

    @Autowired
    SensorStationRepository sensorStationRepository;

    @Autowired
    private SensorStationService sensorStationService;


    Building viktorFranzHessHaus;
    Building architekturGebaude;
    Cluster viktorFranzHessCluster;
    Cluster architekturGebaudeCluster;
    @Autowired
    private RoomRepository roomRepository;

    @BeforeEach
    public void beforeEach() {
        viktorFranzHessHaus = buildingRepository.findByName("Viktor-Franz-Hess-Haus").get();
        viktorFranzHessCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        architekturGebaudeCluster = clusterRepository.findByName("Architektur-Cluster").get();
        architekturGebaude = buildingRepository.findByName("Architektur-Gebäude").get();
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
    public void createSensorStation() {
        SensorStation sensorStation = new SensorStation();
        Room room = roomRepository.findByName("HSA").get();
        RaspberryPi raspberryPi = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get().getRaspberryPis().stream().toList().getFirst();
        sensorStation.setRaspberryPi(raspberryPi);
        sensorStation.setRoom(room);
        assertDoesNotThrow(() -> sensorStationService.save(sensorStation));
        assertTrue(room.getSensorStations().contains(sensorStation));
        assertTrue(raspberryPi.getSensorStations().contains(sensorStation));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void updateSensorStation() {
        SensorStation sensorStation = sensorStationRepository.findById(1L).get();
        RaspberryPi originalRaspberryPi = sensorStation.getRaspberryPi();
        RaspberryPi raspberryPi = clusterRepository.findByName("Architektur-Cluster").get().getRaspberryPis().stream().toList().getFirst();
        Room room = roomRepository.findByName("RR-14").get();
        sensorStation.setRaspberryPi(raspberryPi);
        sensorStation.setRoom(room);
        assertDoesNotThrow(() -> sensorStationService.save(sensorStation));
        assertTrue(room.getSensorStations().contains(sensorStation));
        assertTrue(raspberryPi.getSensorStations().contains(sensorStation));
        System.out.println(originalRaspberryPi);
        System.out.println(raspberryPi);
        assertFalse(originalRaspberryPi.getSensorStations().contains(sensorStation));
        assertFalse(roomRepository.findByName("HSA").get().getSensorStations().contains(sensorStation));
    }



}
