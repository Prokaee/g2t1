package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.AccessControlOperation;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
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
public class ClusterServiceUnitTest {
    @MockitoSpyBean
    private ClusterService clusterService;

    @MockitoBean
    private CommonService commonService;

    @MockitoBean
    private RoomRepository roomRepository;

    private Room room1;
    private Room room2;
    private Cluster cluster1;
    private Cluster cluster2;
    private Network network1;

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

        cluster1 = new Cluster();
        cluster1.setId(1L);
        cluster1.setName("cluster1");
        cluster1.getRooms().add(room1);
        cluster1.setNetwork(network1);

        cluster2 = new Cluster();
        cluster2.setId(2L);
        cluster2.setName("cluster2");
        cluster2.getRooms().add(room2);
        cluster2.setNetwork(network1);

        Mockito
                .when(commonService.loadCluster(cluster1.getId(), AccessControlOperation.UPDATE))
                .thenReturn(cluster1);

        Mockito
                .when(commonService.loadCluster(cluster2.getId(), AccessControlOperation.UPDATE))
                .thenReturn(cluster2);

        Mockito.doAnswer(invocation -> invocation.getArgument(0))
                .when(clusterService)
                .saveCluster(Mockito.any(Cluster.class));
    }

    @Test
    public void testMergeClusters() {
        Cluster result = new Cluster();
        result.getRooms().addAll(List.of(room1, room2));
        result.setNetwork(new Network());

        Mockito
                .when(commonService.loadCluster(result.getId(), AccessControlOperation.UPDATE))
                .thenReturn(result);

        Assertions.assertDoesNotThrow(() -> clusterService.mergeClusters(cluster1.getId(), cluster2.getId(), result));
    }

    @Test
    public void testAutoMergeClusters() {
        Cluster result = clusterService.autoMergeClusters(cluster1.getId(), cluster2.getId());

        Assertions.assertEquals(cluster1.getId(), result.getId());
        Assertions.assertEquals(cluster1.getName(), result.getName());
        Assertions.assertEquals(network1.getId(), result.getNetwork().getId());
        Assertions.assertEquals(Set.of(room1, room2), result.getRooms());
    }

    @Test
    public void testSplitClusters() {

        Cluster toBeSplit = new Cluster();
        toBeSplit.setId(3L);
        toBeSplit.setName("cluster3");
        toBeSplit.getRooms().addAll(List.of(room1, room2));
        toBeSplit.setNetwork(new Network());

        Mockito
                .when(commonService.loadCluster(toBeSplit.getId(), AccessControlOperation.UPDATE))
                .thenReturn(toBeSplit);

        Cluster result = clusterService.splitCluster(toBeSplit.getId(), cluster1);
        Assertions.assertEquals(toBeSplit.getId(), result.getId());
        Assertions.assertEquals(toBeSplit.getName(), result.getName());
        Assertions.assertEquals(Set.of(room2), result.getRooms());
    }

    @Test
    public void testActivateEcoMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.activateEcoMode(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::isEcoModeEnabled));
        }
    }

    @Test
    public void testDeactivateEcoMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.deactivateEcoMode(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::isEcoModeEnabled));
        }
    }

    @Test
    public void testActivateTimedPlayback() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.activateTimedPlayback(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::isTimedPlaybackEnabled));
        }
    }

    @Test
    public void testDeactivateTimedPlayback() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.deactivateTimedPlayback(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::isTimedPlaybackEnabled));
        }
    }

    @Test
    public void testActivateNightMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.activateNightMode(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::getNightModeEnabled));
        }
    }

    @Test
    public void testDeactivateNightMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.deactivateNightMode(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::getNightModeEnabled));
        }
    }

    @Test
    public void testConfigureEcoMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.configureEcoMode(cluster.getId(), Duration.ofMinutes(5));
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room -> room.getEcoModeCooldown().equals(Duration.ofMinutes(5))));
        }
    }

    @Test
    public void testConfigureTimedPlayback() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.configureTimedPlayback(cluster.getId(), LocalTime.of(12, 30, 0));
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room -> room.getTimedPlaybackStart().equals(LocalTime.of(12, 30, 0))));
        }
    }

    @Test
    public void testConfigureNightMode() {
        List<Cluster> clusters = List.of(cluster1, cluster2);

        for (Cluster cluster : clusters) {
            clusterService.configureNightMode(cluster.getId(), LocalTime.of(20, 0, 0), LocalTime.of(6, 0, 0));
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room ->
                    room.getStartTime().equals(LocalTime.of(20, 0, 0)) && room.getEndTime().equals(LocalTime.of(6, 0, 0))));
        }
    }

    @Test
    public void testAutoMergeException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.autoMergeClusters(1L, null)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.autoMergeClusters(null, 2L)
        );
    }

    @Test
    public void testMergeException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(1L, 2L, null)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(1L, null, new Cluster())
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(null, 2L, new Cluster())
        );
    }

    @Test
    public void testSplitException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.splitCluster(null, new Cluster())
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.splitCluster(1L, null)
        );
    }
}
