package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.NetworkRepository;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Iterator;
import java.util.Set;

@SpringBootTest()
@WebAppConfiguration
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class ClusterServiceIntegrationTest {
    
    @Autowired
    ClusterService clusterService;

    @Autowired
    ClusterRepository clusterRepository;

    @MockitoSpyBean
    CommonService commonService;

    @Autowired
    NetworkRepository networkRepository;

    private Network network;
    private Cluster cluster1;
    private Cluster cluster2;
    private Cluster cluster3;

    @BeforeEach
    public void setUp() {
        network = new Network();
        network.setName("Network");
        networkRepository.save(network);

        cluster1 = new Cluster();
        cluster1.setName("Zillertaler Trachtenwelt");
        cluster1.setNetwork(network);

        cluster2 = new Cluster();
        cluster2.setName("Fahrstuhlsystem");
        cluster2.setNetwork(network);

        cluster3 = new Cluster();
        cluster3.setName("Bedroom");
        cluster3.setNetwork(network);

        clusterRepository.save(cluster1);
        clusterRepository.save(cluster2);
        clusterRepository.save(cluster3);
    }

    @AfterEach
    public void tearDown() {
        clusterRepository.deleteAll();
    }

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
        newCluster.setNetwork(network);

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
    public void testDeleteCluster() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        for (Cluster cluster : clusters) {
            clusterService.deleteCluster(cluster);
        }
        clusters = clusterService.getAllClusters();

        Assertions.assertEquals(0, clusters.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void cp() {
        Set<Cluster> clusters = clusterService.getAllClusters();

        //for (Cluster cluster : clusters) {
        //    clusterService.deleteCluster(cluster);
        //}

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
        clusterNullId.setNetwork(network);
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> clusterService.deleteCluster(clusterNullId)
        );

        Cluster clusterNullNetwork = new Cluster();
        clusterNullNetwork.setId(null);
        Assertions.assertThrows(
                IllegalStateException.class, () -> clusterService.deleteCluster(clusterNullNetwork)
        );
    }
}