package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
public class ClusterControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClusterService clusterService;

    @MockitoBean
    private ClusterMapper clusterMapper;

    @MockitoBean
    private ClusterCreateMapper clusterCreateMapper;

    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetClustersByNetwork() throws Exception {
        Long networkId = 1L;
        String networkName = "Network";
        Network network = new Network();
        network.setId(networkId);
        network.setName(networkName);

        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);
        cluster.setNetwork(network);

        Mockito
                .when(clusterService.getAllClustersByNetwork(networkId))
                .thenReturn(Set.of(cluster));

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        networkId,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/cluster/network/" + networkId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllClusters() throws Exception {
        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);

        Mockito
                .when(clusterService.getAllClusters())
                .thenReturn(Set.of(cluster));

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/cluster"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetClusterByUser() throws Exception {
        Long networkId = 1L;
        String networkName = "Network";
        Network network = new Network();
        network.setId(networkId);
        network.setName(networkName);

        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);
        cluster.setNetwork(network);

        Long userId = 1L;
        String username = "admin";
        Userx userx = new Userx();
        userx.setId(userId);
        userx.setUsername(username);
        userx.getNetworks().add(network);

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        Mockito
                .when(clusterService.getAllClustersByUser(userId))
                .thenReturn(Set.of(cluster));

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/cluster/user/" + userId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetCluster() throws Exception {
        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);

        Mockito
                .when(commonService.loadCluster(Mockito.anyLong()))
                .thenReturn(cluster);

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/cluster/" + clusterId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testCreateCluster() throws Exception {
        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);

        ClusterCreateDTO clusterCreateDTO = new ClusterCreateDTO(
                null,
                null,
                null,
                Set.of(),
                Set.of(),
                clusterName
        );

        String json = objectMapper.writeValueAsString(clusterCreateDTO);

        Mockito
                .when(clusterService.saveCluster(Mockito.any()))
                .thenReturn(cluster);

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        Mockito
                .when(clusterCreateMapper.mapFrom(clusterCreateDTO))
                .thenReturn(cluster);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/cluster")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testUpdateCluster() throws Exception {
        Long clusterId = 1L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);

        ClusterDTO clusterDTO = new ClusterDTO(
                clusterId,
                null,
                null,
                null,
                Set.of(),
                Set.of(),
                clusterName
        );

        String json = objectMapper.writeValueAsString(clusterDTO);

        Mockito
                .when(clusterService.saveCluster(Mockito.any()))
                .thenReturn(cluster);

        Mockito
                .when(clusterMapper.mapTo(cluster))
                .thenReturn(new ClusterDTO(
                        clusterId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        clusterName
                ));

        Mockito
                .when(clusterMapper.mapFrom(clusterDTO))
                .thenReturn(cluster);

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/" + clusterId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(clusterId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(clusterName));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testUpdateClusterBadRequest() throws Exception {
        Long clusterId = 1L;
        Long notMatchingClusterId = 10000L;
        String clusterName = "Cluster";
        Cluster cluster = new Cluster();
        cluster.setId(clusterId);
        cluster.setName(clusterName);

        ClusterDTO clusterDTO = new ClusterDTO(
                notMatchingClusterId,
                null,
                null,
                null,
                Set.of(),
                Set.of(),
                clusterName
        );

        String json = objectMapper.writeValueAsString(clusterDTO);

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/" + clusterId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteCluster() throws Exception {

        Mockito
                .when(commonService.loadCluster(Mockito.anyLong()))
                .thenReturn(new Cluster());

        mockMvc
                .perform(MockMvcRequestBuilders.delete("/api/cluster/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMergeClusters() throws Exception {
        Long resultId = 1L;
        String name = "Cluster";
        Cluster result = new Cluster();
        result.setId(1L);
        result.setName(name);

        ClusterDTO clusterDTO = new ClusterDTO(
                resultId,
                null,
                null,
                null,
                Set.of(),
                Set.of(),
                name
        );

        String json = objectMapper.writeValueAsString(clusterDTO);

        Mockito
                .when(clusterService.mergeClusters(Mockito.anyLong(), Mockito.anyLong(), Mockito.any()))
                .thenReturn(result);

        Mockito
                .when(clusterMapper.mapTo(result))
                .thenReturn(new ClusterDTO(
                        resultId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        name
                ));

        Mockito
                .when(clusterMapper.mapFrom(clusterDTO))
                .thenReturn(result);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/cluster/merge/1/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(resultId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testAutoMergeClusters() throws Exception {
        Long resultId = 1L;
        String name = "Cluster";
        Cluster result = new Cluster();
        result.setId(1L);
        result.setName(name);

        Mockito
                .when(clusterService.autoMergeClusters(Mockito.anyLong(), Mockito.anyLong()))
                .thenReturn(result);

        Mockito
                .when(clusterMapper.mapTo(result))
                .thenReturn(new ClusterDTO(
                        resultId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        name
                ));

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/cluster/auto-merge/1/2"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(resultId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSplitCluster() throws Exception {
        Long resultId = 1L;
        String name = "Cluster";
        Cluster result = new Cluster();
        result.setId(1L);
        result.setName(name);

        Long otherId = 2L;
        String otherName = "Other Cluster";
        Cluster otherCluster = new Cluster();
        otherCluster.setId(otherId);
        otherCluster.setName(otherName);

        ClusterCreateDTO clusterCreateDTO = new ClusterCreateDTO(
                null,
                null,
                null,
                Set.of(),
                Set.of(),
                "Other Cluster"
        );

        String json = objectMapper.writeValueAsString(clusterCreateDTO);

        Mockito
                .when(clusterService.splitCluster(Mockito.anyLong(), Mockito.any()))
                .thenReturn(result);

        Mockito
                .when(clusterMapper.mapTo(result))
                .thenReturn(new ClusterDTO(
                        resultId,
                        null,
                        null,
                        null,
                        Set.of(),
                        Set.of(),
                        name
                ));

        Mockito
                .when(clusterCreateMapper.mapFrom(clusterCreateDTO))
                .thenReturn(otherCluster);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/cluster/split/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(resultId))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateEcoMode() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).activateEcoMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/eco-mode/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateEcoMode() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).deactivateEcoMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/eco-mode/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateNightMode() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).activateNightMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/night-mode/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateNightMode() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).deactivateNightMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/night-mode/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateTimedPlayback() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).activateTimedPlayback(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/timed-playback/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateTimedPlayback() throws Exception {

        Mockito
                .doNothing()
                .when(clusterService).deactivateTimedPlayback(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster/timed-playback/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }
}
