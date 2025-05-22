package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaybackAction;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;

@SpringBootTest()
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class ClusterServiceTest {
    
    @MockitoSpyBean
    private ClusterService clusterService;

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClusters() {
        Set<Cluster> clusters = clusterService.getAllClusters();
        for (Cluster cluster : clusters) {
            System.out.println(cluster.getName());
        }
        Assertions.assertEquals(3, clusters.size());
        Assertions.assertNotNull(clusters);
        for (Cluster cluster : clusters) {
            Assertions.assertNotNull(cluster.getId());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClustersByNetwork() {
        Set<Cluster> clusters = clusterService.getAllClustersByNetwork(1L);

        Assertions.assertEquals(2, clusters.size());
        Assertions.assertNotNull(clusters);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClustersByNullNetwork() {
        Set<Cluster> clusters = clusterService.getAllClustersByNetwork(null);

        Assertions.assertEquals(0, clusters.size());
        Assertions.assertNotNull(clusters);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClustersByUser() {
        Userx userx = commonService.getAuthenticatedUser();

        Set<Cluster> clusters = clusterService.getAllClustersByUser(userx.getId());

        Assertions.assertNotNull(clusters);
        Assertions.assertEquals(2, clusters.size());
        for (Cluster cluster : clusters) {
            Network network = commonService.loadNetwork(cluster.getNetwork().getId());
            Assertions.assertTrue(network.getUsers().contains(userx));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClustersByNullUser() {
        Set<Cluster> clusters = clusterService.getAllClustersByUser(null);

        Assertions.assertEquals(0, clusters.size());
        Assertions.assertNotNull(clusters);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadCluster() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            Assertions.assertDoesNotThrow(
                    () -> commonService.loadCluster(cluster.getId())
            );
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadClusterExceptions() {
        clusterRepository.deleteAll();

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> commonService.loadCluster(5000L)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> commonService.loadCluster(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveClusterCreate() {
        Cluster newCluster = new Cluster();
        newCluster.setName("Zillertaler Trachtenwelten II.");
        newCluster.setNetwork(commonService.loadNetwork(1L));

        clusterService.saveCluster(newCluster);

        Assertions.assertNotNull(newCluster.getId());
        Assertions.assertNotNull(newCluster.getCreatedBy());
        Assertions.assertNotNull(newCluster.getUpdatedBy());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveClusterUpdate() {
        Set<Cluster> clusters = clusterService.getAllClusters();
        for (Cluster cluster : clusters) {
            cluster.setName("Oogie Boogie");
            clusterService.saveCluster(cluster);
        }

        clusters = clusterService.getAllClusters();
        for (Cluster cluster : clusters) {
            Assertions.assertNotNull(cluster.getId());
            Assertions.assertNotNull(cluster.getUpdatedBy());
            Assertions.assertEquals("Oogie Boogie", cluster.getName());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveClusterExceptions() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.saveCluster(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteClustersAtOnce() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.deleteCluster(cluster);
        }
        clusters = clusterService.getAllClusters();

        Assertions.assertEquals(0, clusters.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteClustersSeparately() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        while (!clusters.isEmpty()) {
            clusters = clusterService.getAllClusters();
            Iterator<Cluster> iterator = clusters.iterator();
            if (iterator.hasNext()) {
                clusterService.deleteCluster(clusters.iterator().next());
            }
        }

        clusters = clusterService.getAllClusters();

        Assertions.assertEquals(0, clusters.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteClusterException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.deleteCluster(null)
        );

        Cluster clusterNullId = new Cluster();
        clusterNullId.setId(null);
        clusterNullId.setNetwork(commonService.loadNetwork(1L));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.deleteCluster(clusterNullId)
        );

        Cluster clusterNullNetwork = new Cluster();
        clusterNullNetwork.setId(null);
        Assertions.assertThrows(
                IllegalStateException.class, () -> clusterService.deleteCluster(clusterNullNetwork)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateEcoMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.activateEcoMode(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::isEcoModeEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateEcoMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.deactivateEcoMode(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::isEcoModeEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateTimedPlayback() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.activateTimedPlayback(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::isTimedPlaybackEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateTimedPlayback() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.deactivateTimedPlayback(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::isTimedPlaybackEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateNightMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.activateNightMode(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(Room::getNightModeEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateNightMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.deactivateNightMode(cluster.getId());
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().noneMatch(Room::getNightModeEnabled));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureEcoMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.configureEcoMode(cluster.getId(), Duration.ofMinutes(5));
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room -> room.getEcoModeCooldown().equals(Duration.ofMinutes(5))));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureTimedPlayback() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.configureTimedPlayback(cluster.getId(), LocalTime.of(12, 30, 0));
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room -> room.getTimedPlaybackStart().equals(LocalTime.of(12, 30, 0))));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureNightMode() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.configureNightMode(cluster.getId(), LocalTime.of(20, 0, 0), LocalTime.of(6, 0, 0));
            cluster = commonService.loadCluster(cluster.getId());
            Assertions.assertTrue(cluster.getRooms().stream().allMatch(room ->
                    room.getStartTime().equals(LocalTime.of(20, 0, 0)) && room.getEndTime().equals(LocalTime.of(6, 0, 0))));
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testAutoMergeException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(1L, null)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(null, 2L)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMergeException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(1L, null)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.mergeClusters(null, null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSplitException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.splitCluster(null, new Cluster())
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.splitCluster(1L, null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSplitClusters() {
        Cluster toBeSplit = new Cluster();
        toBeSplit.setNetwork(commonService.loadNetwork(1L));
        toBeSplit.setName("toBeSplit");
        toBeSplit.getRooms().add(commonService.loadRoom(1L));
        toBeSplit.getRooms().add(commonService.loadRoom(2L));
        toBeSplit = clusterService.saveCluster(toBeSplit);

        Cluster splitTo = new Cluster();
        splitTo.setNetwork(commonService.loadNetwork(1L));
        splitTo.getRooms().add(commonService.loadRoom(1L));

        Cluster result = clusterService.splitCluster(toBeSplit.getId(), splitTo);

        Assertions.assertNotNull(result.getId());
        Assertions.assertEquals(splitTo.getName(), result.getName());
        Assertions.assertEquals(Set.of(commonService.loadRoom(1L)), result.getRooms());
        Assertions.assertEquals(Set.of(commonService.loadRoom(2L)), commonService.loadCluster(toBeSplit.getId()).getRooms());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMergeClusters() {
        Cluster cluster1 = commonService.loadCluster(1L);
        Cluster cluster2 = commonService.loadCluster(3L);
        Network network1 = commonService.loadNetwork(1L);

        Cluster result = clusterService.mergeClusters(cluster1.getId(), cluster2.getId());

        Assertions.assertEquals(cluster1.getId(), result.getId());
        Assertions.assertEquals(cluster1.getName(), result.getName());
        Assertions.assertEquals(network1.getId(), result.getNetwork().getId());
        Assertions.assertEquals(Set.of(commonService.loadRoom(1L), commonService.loadRoom(2L), commonService.loadRoom(3L)), result.getRooms());
    }

    @Transactional
    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testAdjustClusterTowardsPlayback(){
        Cluster viktorCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        clusterService.adjustClusterTowardsPlayback(viktorCluster.getId(), PlaybackAction.START_DEFAULT);
        Cluster loadedCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        Assertions.assertTrue(loadedCluster.getIsPlaying());
        Assertions.assertEquals(loadedCluster.getPlaylist1().getId(), loadedCluster.getCurrentPlaylistId());
        Assertions.assertEquals(loadedCluster.getPlaylist1().getSongs().stream().min(Comparator.comparing(Song::getId)).get().getId(), loadedCluster.getCurrentSongId());

        clusterService.adjustClusterTowardsPlayback(viktorCluster.getId(), PlaybackAction.START_ALTERNATIVE);
        loadedCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        Assertions.assertTrue(loadedCluster.getIsPlaying());
        Assertions.assertEquals(loadedCluster.getPlaylist2().getId(), loadedCluster.getCurrentPlaylistId());
        Assertions.assertEquals(loadedCluster.getPlaylist2().getSongs().stream().min(Comparator.comparing(Song::getId)).get().getId(), loadedCluster.getCurrentSongId());

        clusterService.adjustClusterTowardsPlayback(viktorCluster.getId(), PlaybackAction.STOP);
        loadedCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        Assertions.assertFalse(loadedCluster.getIsPlaying());

        Long oldSong = loadedCluster.getCurrentSongId();
        clusterService.adjustClusterTowardsPlayback(viktorCluster.getId(), PlaybackAction.SKIP);
        loadedCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        Assertions.assertTrue(loadedCluster.getIsPlaying());
        Assertions.assertEquals(loadedCluster.getPlaylist2().getId(), loadedCluster.getCurrentPlaylistId());
        Assertions.assertEquals(oldSong + 1, loadedCluster.getCurrentSongId());
    }
}
