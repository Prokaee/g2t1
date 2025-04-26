package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.AccessControlOperation;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.web.WebAppConfiguration;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@SpringBootTest
@WebAppConfiguration
public class NetworkServiceUnitTest {
    @MockitoSpyBean
    private NetworkService networkService;

    @MockitoSpyBean
    private ClusterService clusterService;

    @MockitoBean
    private RoomRepository roomRepository;

    @MockitoBean
    private CommonService commonService;

    private Room room1;
    private Room room2;
    private Cluster cluster1;
    private Cluster cluster2;
    private Network network1;
    private Network network2;

    @BeforeEach
    public void setup() {
        room1 = new Room();
        room1.setId(1L);
        room1.setName("room1");

        room2 = new Room();
        room2.setId(2L);
        room2.setName("room2");

        network1 = new Network();
        network1.setId(1L);
        network1.setName("network1");

        network2 = new Network();
        network2.setId(2L);
        network2.setName("Network2");

        cluster1 = new Cluster();
        cluster1.setId(1L);
        cluster1.setName("cluster1");
        cluster1.getRooms().add(room1);
        cluster1.setNetwork(network1);

        cluster2 = new Cluster();
        cluster2.setId(2L);
        cluster2.setName("cluster2");
        cluster2.getRooms().add(room2);
        cluster2.setNetwork(network2);

        Mockito
                .when(commonService.loadNetwork(network1.getId(), AccessControlOperation.UPDATE))
                .thenReturn(network1);

        Mockito
                .when(commonService.loadNetwork(network2.getId(), AccessControlOperation.UPDATE))
                .thenReturn(network2);

        Mockito
                .when(commonService.loadCluster(cluster1.getId(), AccessControlOperation.UPDATE))
                .thenReturn(cluster1);

        Mockito
                .when(commonService.loadCluster(cluster2.getId(), AccessControlOperation.UPDATE))
                .thenReturn(cluster2);

        Mockito.doAnswer(invocation -> invocation.getArgument(0))
                .when(networkService)
                .saveNetwork(Mockito.any(Network.class));

        Mockito
                .when(clusterService.getAllClustersByNetwork(1L))
                .thenReturn(Set.of(cluster1));
        Mockito
                .when(clusterService.getAllClustersByNetwork(2L))
                .thenReturn(Set.of(cluster2));

        Mockito.doAnswer(invocation -> invocation.getArgument(0))
                .when(clusterService)
                .saveCluster(Mockito.any(Cluster.class));
    }

    @Test
    public void testActivateEcoMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.activateEcoMode(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(Room::isEcoModeEnabled)));
        }
    }

    @Test
    public void testDeactivateEcoMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.deactivateEcoMode(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .noneMatch(Room::isEcoModeEnabled)));
        }
    }

    @Test
    public void testActivateTimedPlayback() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.activateTimedPlayback(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(Room::isTimedPlaybackEnabled)));
        }
    }

    @Test
    public void testDeactivateTimedPlayback() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.deactivateTimedPlayback(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .noneMatch(Room::isTimedPlaybackEnabled)));
        }
    }

    @Test
    public void testActivateNightMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.activateNightMode(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(Room::getNightModeEnabled)));
        }
    }

    @Test
    public void testDeactivateNightMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.deactivateNightMode(network.getId());
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .noneMatch(Room::getNightModeEnabled)));
        }
    }

    @Test
    public void testConfigureEcoMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.configureEcoMode(network.getId(), Duration.ofMinutes(5));
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(room -> Duration.ofMinutes(5).equals(room.getEcoModeCooldown()))));
        }
    }

    @Test
    public void testConfigureTimedPlayback() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.configureTimedPlayback(network.getId(), LocalTime.of(12, 30, 0));
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(room -> LocalTime.of(12, 30, 0).equals(room.getTimedPlaybackStart()))));
        }
    }

    @Test
    public void testConfigureNightMode() {
        List<Network> networks = List.of(network1, network2);

        for (Network network : networks) {
            networkService.configureNightMode(network.getId(), LocalTime.of(20, 0, 0), LocalTime.of(6, 0, 0));
            Assertions.assertTrue(clusterService.getAllClustersByNetwork(network.getId()).stream()
                    .allMatch(cluster -> cluster.getRooms().stream()
                            .allMatch(room ->
                                    LocalTime.of(20, 0, 0).equals(room.getStartTime()) &&
                                    LocalTime.of(6, 0, 0).equals(room.getEndTime()))));
        }
    }
}
