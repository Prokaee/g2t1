package at.qe.skeleton.tests.AccessControl;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class NetUserAccessControlTest {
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
    Userx netUser;                                 //id: 2000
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

    Playlist playlistPrivate;
    Playlist playlistInternTechnik;
    Playlist playlistPublic;

    @BeforeEach
    public void beforeEach() {
        netUser = userxRepository.findFirstByUsername("user2").get();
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

        playlistPrivate = playlistRepository.findById(1L).get();
        playlistInternTechnik = playlistRepository.findById(2L).get();
        playlistPublic = playlistRepository.findById(3L).get();
    }


    @Transactional
    @Test
    public void buildingInNetwork() {
        assertDoesNotThrow(() -> vfhh.loadAccessControl(netUser));
        assertThrows(SecurityException.class, () -> vfhh.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> vfhh.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> vfhh.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void buildingNotInNetwork() {
        assertThrows(SecurityException.class, () -> architecture.loadAccessControl(netUser));
        assertThrows(SecurityException.class, () -> architecture.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> architecture.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> architecture.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void roomInNetwork() {
        assertDoesNotThrow(() -> hsa.loadAccessControl(netUser));
        assertThrows(SecurityException.class, () -> hsa.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> hsa.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> hsa.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void roomNotInNetwork() {
        assertThrows(SecurityException.class,() -> rr14.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> rr14.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> rr14.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> rr14.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void speakerInNetwork() {
        assertDoesNotThrow(() -> speakerHSA.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> speakerHSA.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> speakerHSA.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> speakerHSA.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void speakerNotInNetwork() {
        assertThrows(SecurityException.class,() -> speakerRR14.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> speakerRR14.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> speakerRR14.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> speakerRR14.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void sensorStationInNetwork() {
        assertDoesNotThrow(() -> sensorStationHSA.loadAccessControl(netUser));
        assertThrows(SecurityException.class, () -> sensorStationHSA.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> sensorStationHSA.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> sensorStationHSA.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void sensorStationNotInNetwork() {
        assertThrows(SecurityException.class,() -> sensorStationRR14.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> sensorStationRR14.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> sensorStationRR14.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> sensorStationRR14.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void raspberryPiInNetwork() {
        assertDoesNotThrow(() -> raspberryPiTechnik.loadAccessControl(netUser));
        assertThrows(SecurityException.class, () -> raspberryPiTechnik.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> raspberryPiTechnik.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> raspberryPiTechnik.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void raspberryPiNotInNetwork() {
        assertThrows(SecurityException.class,() -> raspberryPiSowi.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> raspberryPiSowi.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> raspberryPiSowi.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class, () -> raspberryPiSowi.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void clusterInNetwork() {
        assertDoesNotThrow(() -> clusterVfhh.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> clusterVfhh.manageAccessControl(netUser));
        assertThrows(SecurityException.class, () -> clusterVfhh.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> clusterVfhh.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void clusterNotInNetwork() {
        assertThrows(SecurityException.class,() -> clusterArchitecture.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> clusterArchitecture.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> clusterArchitecture.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> clusterArchitecture.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void netUserInNetwork() {
        assertDoesNotThrow(() -> networkTechnik.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> networkTechnik.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> networkTechnik.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> networkTechnik.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void netUserNotInNetwork() {
        assertThrows(SecurityException.class,() -> networkSowi.loadAccessControl(netUser));
        assertThrows(SecurityException.class,() -> networkSowi.manageAccessControl(netUser));
        assertThrows(SecurityException.class,() -> networkSowi.authorizeCreateOperation(netUser));
        assertThrows(SecurityException.class,() -> networkSowi.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void accessPrivatePlaylistSuccess(){
        assertDoesNotThrow(() -> playlistPrivate.loadAccessControl(netUser));
        assertDoesNotThrow(() -> playlistPrivate.manageAccessControl(netUser));
        assertDoesNotThrow(() -> playlistPrivate.authorizeDeleteOperation(netUser));
    }

    @Transactional
    @Test
    public void accessPrivatePlaylistFail(){
        Userx elvis = userxRepository.findById(4000L).get();
        elvis.setRoles(Set.of(UserxRole.NET_USER));
        assertThrows(SecurityException.class,() -> playlistPrivate.loadAccessControl(elvis));
        assertThrows(SecurityException.class,() -> playlistPrivate.manageAccessControl(elvis));
        assertThrows(SecurityException.class,() -> playlistPrivate.authorizeDeleteOperation(elvis));
    }

    @Transactional
    @Test
    public void accessInternalPlaylistSuccess(){
        Userx susi = userxRepository.findById(2000L).get();
        assertDoesNotThrow(() -> playlistInternTechnik.loadAccessControl(susi));
        assertThrows(SecurityException.class,() -> playlistInternTechnik.manageAccessControl(susi));
        assertThrows(SecurityException.class,() -> playlistInternTechnik.authorizeDeleteOperation(susi));
    }

    @Transactional
    @Test
    public void accessInternalPlaylistFailure(){
        Userx elvis = userxRepository.findById(4000L).get();
        elvis.setRoles(Set.of(UserxRole.NET_USER));
        assertThrows(SecurityException.class,() -> playlistInternTechnik.loadAccessControl(elvis));
        assertThrows(SecurityException.class,() -> playlistInternTechnik.manageAccessControl(elvis));
        assertThrows(SecurityException.class,() -> playlistInternTechnik.authorizeDeleteOperation(elvis));
    }

    @Transactional
    @Test
    public void accessPublicPlaylistSuccess(){
        Userx elvis = userxRepository.findById(4000L).get();
        elvis.setRoles(Set.of(UserxRole.NET_USER));
        assertDoesNotThrow(() -> playlistPublic.loadAccessControl(elvis));
        assertThrows(SecurityException.class,() -> playlistPublic.manageAccessControl(elvis));
    }

    @Transactional
    @Test
    public void createPlaylistSuccess(){
        Playlist playlist = new Playlist();
        assertDoesNotThrow(() -> playlist.authorizeCreateOperation(netUser));
    }
}
