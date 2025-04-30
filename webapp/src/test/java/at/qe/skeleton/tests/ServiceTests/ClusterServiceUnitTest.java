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










}
