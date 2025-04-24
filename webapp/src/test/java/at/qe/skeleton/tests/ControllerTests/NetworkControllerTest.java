package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.mappers.NetworkCreateMapper;
import at.qe.skeleton.mappers.NetworkMapper;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import at.qe.skeleton.services.UserxService;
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

import java.util.Optional;
import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class NetworkControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NetworkService networkService;

    @MockitoBean
    private NetworkMapper networkMapper;

    @MockitoBean
    private NetworkCreateMapper networkCreateMapper;

    @MockitoBean
    private UserxService userxService;

    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllNetworks() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);
        Set<Network> networks = Set.of(network);

        Mockito
                .when(networkService.getAllNetworks())
                .thenReturn(networks);
        Mockito
                .when(networkMapper.mapTo(Mockito.any(Network.class)))
                .thenReturn(
                        new NetworkDTO(
                                id,
                                null,
                                null,
                                name
                        )
                );

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetworksByUser() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);
        Set<Network> networks = Set.of(network);

        Long userId = 1L;
        Userx userx = new Userx();
        userx.setId(userId);
        userx.setNetworks(networks);
        network.setUsers(Set.of(userx));

        Mockito
                .when(userxService.loadUser(1L))
                .thenReturn(Optional.of(userx));
        Mockito
                .when(networkMapper.mapTo(Mockito.any(Network.class)))
                .thenReturn(
                        new NetworkDTO(
                                id,
                                null,
                                null,
                                name
                        )
                );

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/user/" + userId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetworksByUserNotFound() throws Exception {
        Long userId = 1L;
        Mockito
                .when(userxService.loadUser(userId))
                .thenReturn(Optional.empty());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/user/" + userId))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetwork() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);

        Mockito
                .when(commonService.loadNetwork(id))
                .thenReturn(network);

        Mockito
                .when(networkMapper.mapTo(Mockito.any(Network.class)))
                .thenReturn(new NetworkDTO(
                        id,
                        Set.of(),
                        Set.of(),
                        name
                ));

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/" + id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testCreateNetwork() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);

        Mockito
                .when(networkService.saveNetwork(Mockito.any(Network.class)))
                .thenReturn(network);
        Mockito
                .when(networkMapper.mapTo(Mockito.any(Network.class)))
                .thenReturn(
                        new NetworkDTO(
                                id,
                                null,
                                null,
                                name
                        )
                );
        Mockito
                .when(networkCreateMapper.mapFrom(Mockito.any(NetworkCreateDTO.class)))
                .thenReturn(
                        network
                );

        String json = objectMapper.writeValueAsString(new NetworkCreateDTO(null, null, "Technik"));

        mockMvc
                .perform(MockMvcRequestBuilders
                        .post("/api/network")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdateNetwork() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);

        Mockito
                .when(networkService.saveNetwork(Mockito.any(Network.class)))
                .thenReturn(network);
        Mockito
                .when(networkMapper.mapTo(Mockito.any(Network.class)))
                .thenReturn(
                        new NetworkDTO(
                                id,
                                null,
                                null,
                                name
                        )
                );
        Mockito
                .when(networkMapper.mapFrom(Mockito.any(NetworkDTO.class)))
                .thenReturn(
                        network
                );

        String json = objectMapper.writeValueAsString(new NetworkDTO(id, null, null, "Technik"));

        mockMvc
                .perform(MockMvcRequestBuilders
                        .patch("/api/network/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdateNetworkBadRequest() throws Exception {
        Long notMatchingId = 10000L;
        String name = "Technik";
        Network network = new Network();
        network.setId(notMatchingId);
        network.setName(name);

        String json = objectMapper.writeValueAsString(new NetworkDTO(notMatchingId, null, null, "Technik"));

        mockMvc
                .perform(MockMvcRequestBuilders
                        .patch("/api/network/" + 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testDeleteNetwork() throws Exception {
        Long id = 1L;
        String name = "Technik";
        Network network = new Network();
        network.setId(id);
        network.setName(name);

        Mockito
                .doNothing()
                .when(networkService).deleteNetwork(Mockito.any(Network.class));

        Mockito
                .when(commonService.loadNetwork(Mockito.any(Long.class)))
                .thenReturn(network);

        mockMvc
                .perform(MockMvcRequestBuilders
                        .delete("/api/network/" + id))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        Mockito
                .verify(networkService, Mockito.times(1))
                .deleteNetwork(Mockito.any(Network.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateEcoMode() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).activateEcoMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/eco-mode/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateEcoMode() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).deactivateEcoMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/eco-mode/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateNightMode() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).activateNightMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/night-mode/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateNightMode() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).deactivateNightMode(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/night-mode/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testActivateTimedPlayback() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).activateTimedPlayback(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/timed-playback/activate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeactivateTimedPlayback() throws Exception {

        Mockito
                .doNothing()
                .when(networkService).deactivateTimedPlayback(Mockito.anyLong());

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/network/timed-playback/deactivate/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }
}
