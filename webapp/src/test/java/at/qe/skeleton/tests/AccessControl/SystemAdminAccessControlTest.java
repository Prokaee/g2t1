package at.qe.skeleton.tests.AccessControl;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SystemAdminAccessControlTest {

    @Autowired
    UserxRepository userxRepository;

    @Autowired
    BuildingRepository buildingRepository;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    SpeakerRepository speakerRepository;

    @Autowired
    SensorStationRepository stationRepository;

    @Autowired
    RaspberryPiRepository raspberryPiRepository;

    @Autowired
    ClusterRepository clusterRepository;

    @Autowired
    NetworkRepository networkRepository;

    @Autowired
    PlaylistRepository playlistRepository;

    Userx admin;
    Building vfhh;
    Room hsa;
    Speaker speaker;
    SensorStation sensorStation;
    RaspberryPi raspberryPi;
    Cluster vfhhCluster;
    Network technikNetwork;
    Playlist playlist;



    @BeforeEach
    public void beforeEach() {
        admin = userxRepository.findFirstByUsername("admin").get();
        vfhh = buildingRepository.findById(1L).get();
        hsa = roomRepository.findById(1L).get();
        speaker = speakerRepository.findById(1L).get();
        sensorStation = stationRepository.findById(1L).get();
        raspberryPi = raspberryPiRepository.findById(1L).get();
        vfhhCluster = clusterRepository.findById(1L).get();
        playlist = playlistRepository.findById(1L).get();
        technikNetwork = networkRepository.findById(1L).get();
    }

    @Test
    public void buildingLoadSuccess() {
        assertDoesNotThrow(() -> vfhh.loadAccessControl(admin));
        assertDoesNotThrow(() -> vfhh.manageAccessControl(admin));
        assertDoesNotThrow(() -> hsa.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> hsa.authorizeDeleteOperation(admin));
    }
    @Test
    public void roomLoadSuccess() {
        assertDoesNotThrow(() -> hsa.loadAccessControl(admin));
        assertDoesNotThrow(() -> hsa.manageAccessControl(admin));
        assertDoesNotThrow(() -> hsa.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> hsa.authorizeDeleteOperation(admin));
    }

    @Test
    public void speakerLoadSuccess() {
        assertDoesNotThrow(() -> speaker.loadAccessControl(admin));
        assertDoesNotThrow(() -> speaker.manageAccessControl(admin));
        assertDoesNotThrow(() -> speaker.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> speaker.authorizeDeleteOperation(admin));
    }

    @Test
    public void raspberryPiLoadSuccess() {
        assertDoesNotThrow(() -> raspberryPi.loadAccessControl(admin));
        assertDoesNotThrow(() -> raspberryPi.manageAccessControl(admin));
        assertDoesNotThrow(() -> raspberryPi.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> raspberryPi.authorizeDeleteOperation(admin));
    }

    @Test
    public void clusterLoadSuccess() {
        assertDoesNotThrow(() -> vfhhCluster.loadAccessControl(admin));
        assertDoesNotThrow(() -> vfhhCluster.manageAccessControl(admin));
        assertDoesNotThrow(() -> vfhhCluster.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> vfhhCluster.authorizeDeleteOperation(admin));
    }

    @Test
    public void networkLoadSuccess() {
        assertDoesNotThrow(() -> technikNetwork.loadAccessControl(admin));
        assertDoesNotThrow(() -> technikNetwork.manageAccessControl(admin));
        assertDoesNotThrow(() -> technikNetwork.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> technikNetwork.authorizeDeleteOperation(admin));
    }

    @Test
    public void playlistLoadSuccess() {
        assertDoesNotThrow(() -> playlist.loadAccessControl(admin));
        assertDoesNotThrow(() -> playlist.manageAccessControl(admin));
        assertDoesNotThrow(() -> playlist.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> playlist.authorizeDeleteOperation(admin));
    }

    @Test
    public void sensorStationLoadSuccess() {
        assertDoesNotThrow(() -> sensorStation.loadAccessControl(admin));
        assertDoesNotThrow(() -> sensorStation.manageAccessControl(admin));
        assertDoesNotThrow(() -> sensorStation.authorizeCreateOperation(admin));
        assertDoesNotThrow(() -> sensorStation.authorizeDeleteOperation(admin));
    }

}
