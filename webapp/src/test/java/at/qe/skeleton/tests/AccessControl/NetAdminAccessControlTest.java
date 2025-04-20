package at.qe.skeleton.tests.AccessControl;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class NetAdminAccessControlTest {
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

    //this test uses User: user1 a.k.a. susi kaufgern
    Userx netAdmin;                                 //id: 2000
    Building vfhh;                                  //id: 1
    Building architecture;                          //id: 3
    Room hsa;                                       //id: 1
    Room rr14;                                      //id: 4
    Speaker speakerHSA;                             //id: 1
    Speaker speakerRR14;                            //id: 2
    SensorStation sensorStationHSA;                 //id: 1
    SensorStation sensorStationRR14;                //id: 3
    RaspberryPi raspberryPiTechnik;                 //id: 1
    RaspberryPi raspberryPiSowi;                    //id: 2
    Cluster clusterVfhh;                            //id: 1
    Cluster clusterArchitecture;                    //id: 2
    Network networkTechnik;                         //id: 1
    Network networkSowi;                            //id: 2

    @BeforeEach
    public void beforeEach() {
        netAdmin = userxRepository.findFirstByUsername("user1").get();
        vfhh = buildingRepository.findById(1L).get();
        architecture = buildingRepository.findById(3L).get();
        hsa = roomRepository.findById(1L).get();
        rr14 = roomRepository.findById(4L).get();
        speakerHSA = speakerRepository.findById(1L).get();
        speakerRR14 = speakerRepository.findById(2L).get();
        sensorStationHSA = stationRepository.findById(1L).get();
        sensorStationRR14 = stationRepository.findById(3L).get();
        raspberryPiTechnik = raspberryPiRepository.findById(1L).get();
        raspberryPiSowi = raspberryPiRepository.findById(2L).get();
        clusterVfhh = clusterRepository.findById(1L).get();
        clusterArchitecture = clusterRepository.findById(2L).get();
        networkTechnik = networkRepository.findById(1L).get();
        networkSowi = networkRepository.findById(2L).get();
    }


    @Transactional
    @Test
    public void buildingInNetwork() {
        assertDoesNotThrow(() -> vfhh.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class, () -> vfhh.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class, () -> vfhh.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class, () -> vfhh.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void buildingNotInNetwork() {
        assertThrows(SecurityException.class, () -> architecture.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class, () -> architecture.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class, () -> architecture.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class, () -> architecture.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void roomInNetwork() {
        assertDoesNotThrow(() -> hsa.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> hsa.manageAccessControl(netAdmin));
        assertDoesNotThrow(() -> hsa.authorizeCreateOperation(netAdmin));
        assertDoesNotThrow(() -> hsa.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void roomNotInNetwork() {
        assertThrows(SecurityException.class,() -> rr14.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> rr14.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> rr14.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> rr14.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void speakerInNetwork() {
        assertDoesNotThrow(() -> speakerHSA.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> speakerHSA.manageAccessControl(netAdmin));
        assertDoesNotThrow(() -> speakerHSA.authorizeCreateOperation(netAdmin));
        assertDoesNotThrow(() -> speakerHSA.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void speakerNotInNetwork() {
        assertThrows(SecurityException.class,() -> speakerRR14.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> speakerRR14.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> speakerRR14.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> speakerRR14.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void sensorStationInNetwork() {
        assertDoesNotThrow(() -> sensorStationHSA.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> sensorStationHSA.manageAccessControl(netAdmin));
        assertDoesNotThrow(() -> sensorStationHSA.authorizeCreateOperation(netAdmin));
        assertDoesNotThrow(() -> sensorStationHSA.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void sensorStationNotInNetwork() {
        assertThrows(SecurityException.class,() -> sensorStationRR14.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> sensorStationRR14.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> sensorStationRR14.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> sensorStationRR14.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void raspberryPiInNetwork() {
        assertDoesNotThrow(() -> raspberryPiTechnik.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> raspberryPiTechnik.manageAccessControl(netAdmin));
        assertDoesNotThrow(() -> raspberryPiTechnik.authorizeCreateOperation(netAdmin));
        assertDoesNotThrow(() -> raspberryPiTechnik.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void raspberryPiNotInNetwork() {
        assertThrows(SecurityException.class,() -> raspberryPiSowi.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> raspberryPiSowi.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> raspberryPiSowi.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> raspberryPiSowi.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void clusterInNetwork() {
        assertDoesNotThrow(() -> clusterVfhh.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> clusterVfhh.manageAccessControl(netAdmin));
        assertDoesNotThrow(() -> clusterVfhh.authorizeCreateOperation(netAdmin));
        assertDoesNotThrow(() -> clusterVfhh.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void clusterNotInNetwork() {
        assertThrows(SecurityException.class,() -> clusterArchitecture.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> clusterArchitecture.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> clusterArchitecture.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> clusterArchitecture.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void netAdminInNetwork() {
        assertDoesNotThrow(() -> networkTechnik.loadAccessControl(netAdmin));
        assertDoesNotThrow(() -> networkTechnik.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> networkTechnik.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> networkTechnik.authorizeDeleteOperation(netAdmin));
    }

    @Transactional
    @Test
    public void netAdminNotInNetwork() {
        assertThrows(SecurityException.class,() -> networkSowi.loadAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> networkSowi.manageAccessControl(netAdmin));
        assertThrows(SecurityException.class,() -> networkSowi.authorizeCreateOperation(netAdmin));
        assertThrows(SecurityException.class,() -> networkSowi.authorizeDeleteOperation(netAdmin));
    }
}
