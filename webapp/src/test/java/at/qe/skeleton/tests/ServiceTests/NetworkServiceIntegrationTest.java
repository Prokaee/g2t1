package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.repositories.NetworkRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest()
@WebAppConfiguration
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class NetworkServiceIntegrationTest {

    @Autowired
    NetworkService networkService;

    @Autowired
    NetworkRepository networkRepository;

    @Autowired
    CommonService commonService;

    @BeforeEach
    public void setUp() {
        Network network1 = new Network();
        network1.setName("Zillertaler Trachtenwelt");

        Network network2 = new Network();
        network2.setName("Fahrstuhlsystem");

        Network network3 = new Network();
        network3.setName("Bedroom");

        networkRepository.save(network1);
        networkRepository.save(network2);
        networkRepository.save(network3);
    }

    @AfterEach
    public void tearDown() {
        networkRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllNetworks() {
        Set<Network> networks = networkService.getAllNetworks();
        for (Network network : networks) {
            System.out.println(network.getName());
        }
        Assertions.assertEquals(3, networks.size());
        Assertions.assertNotNull(networks);
        for (Network network : networks) {
            Assertions.assertNotNull(network.getId());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadNetwork() {
        Set<Network> networks = networkService.getAllNetworks();

        for (Network network : networks) {
            Assertions.assertDoesNotThrow(
                    () -> commonService.loadNetwork(network.getId())
            );
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testLoadNetworkExceptions() {
        networkRepository.deleteAll();

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> commonService.loadNetwork(5000L)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> commonService.loadNetwork(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveNetworkCreate() {

        Network newNetwork = new Network();
        newNetwork.setName("Zillertaler Trachtenwelten II.");

        networkService.saveNetwork(newNetwork);

        Assertions.assertNotNull(newNetwork.getId());
        Assertions.assertNotNull(newNetwork.getCreatedBy());
        Assertions.assertNotNull(newNetwork.getUpdatedBy());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveNetworkUpdate() {
        Set<Network> networks = networkService.getAllNetworks();
        for (Network network : networks) {
            network.setName("Oogie Boogie");
            networkService.saveNetwork(network);
        }

        networks = networkService.getAllNetworks();
        for (Network network : networks) {
            Assertions.assertNotNull(network.getId());
            Assertions.assertNotNull(network.getUpdatedBy());
            Assertions.assertEquals("Oogie Boogie", network.getName());
        }
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSaveNetworkExceptions() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> networkService.saveNetwork(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteNetwork() {
        Set<Network> networks = networkService.getAllNetworks();

        for (Network network : networks) {
            networkService.deleteNetwork(network);
        }
        networks = networkService.getAllNetworks();

        Assertions.assertEquals(0, networks.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteNetworkException() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> networkService.deleteNetwork((Network) null)
        );

        Network networkNullId = new Network();
        networkNullId.setId(null);
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> networkService.deleteNetwork(networkNullId)
        );
    }
}