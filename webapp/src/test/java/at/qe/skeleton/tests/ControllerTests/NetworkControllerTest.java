package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.configs.JwtConfig;
import at.qe.skeleton.configs.JwtTokenProvider;
import at.qe.skeleton.configs.TokenAuthenticationFilter;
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
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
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

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoSpyBean
    private TokenAuthenticationFilter tokenAuthenticationFilter;

    @MockitoBean
    private JwtConfig jwtConfig;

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

    @BeforeEach
    void setUp() throws Exception {
        // mock setup of the Authentication Filter
        Mockito.doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(tokenAuthenticationFilter).doFilterInternal(
                Mockito.any(HttpServletRequest.class),
                Mockito.any(HttpServletResponse.class),
                Mockito.any(FilterChain.class)
        );

        Jws<Claims> mockJws = Mockito.mock(Jws.class);
        Claims mockClaims = Mockito.mock(Claims.class);
        Mockito.when(mockClaims.getSubject()).thenReturn("admin");
        Mockito.when(mockJws.getPayload()).thenReturn(mockClaims);
        Mockito.when(jwtTokenProvider.validateTokenAndGetJws(Mockito.anyString()))
                .thenReturn(Optional.of(mockJws));
    }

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

        ObjectMapper objectMapper = new ObjectMapper();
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

        ObjectMapper objectMapper = new ObjectMapper();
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
}
