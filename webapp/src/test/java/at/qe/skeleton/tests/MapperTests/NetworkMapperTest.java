package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.mappers.NetworkCreateMapper;
import at.qe.skeleton.mappers.NetworkMapper;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class NetworkMapperTest {
    @Autowired
    private NetworkMapper networkMapper;

    @Autowired
    private NetworkCreateMapper networkCreateMapper;

    @Autowired
    private NetworkService networkService;

    @Autowired
    CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Network network = commonService.loadNetwork(1L);

        NetworkDTO dto = networkMapper.mapTo(network);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals("Technik", dto.name());
        Assertions.assertEquals(1L, network.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        NetworkDTO networkDTO = new NetworkDTO(
                existingId,
                Set.of(),
                Set.of(),
                "Existing Network"
        );

        Network network = networkMapper.mapFrom(networkDTO);

        Assertions.assertNotNull(network);
        Assertions.assertEquals(existingId, network.getId());
        Assertions.assertEquals(Set.of(), network.getUsers());
        Assertions.assertEquals(Set.of(), network.getClusters());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        NetworkDTO networkDTO = new NetworkDTO(
                null,
                Set.of(),
                Set.of(),
                "A brand new Network"
        );

        Network network = networkMapper.mapFrom(networkDTO);

        Assertions.assertNotNull(network);
        Assertions.assertNull(network.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> networkCreateMapper.mapTo(new Network())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> networkCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        NetworkCreateDTO networkCreateDTO = new NetworkCreateDTO(
                Set.of(),
                Set.of(),
                "Existing Network"
        );

        Network network = networkCreateMapper.mapFrom(networkCreateDTO);

        Assertions.assertNotNull(network);
        Assertions.assertNull(network.getId());
        Assertions.assertEquals(Set.of(), network.getClusters());
        Assertions.assertEquals(Set.of(), network.getUsers());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        NetworkCreateDTO networkCreateDTO = new NetworkCreateDTO(
                Set.of(),
                Set.of(),
                "Existing Network"
        );

        Network network = networkCreateMapper.mapFrom(networkCreateDTO);


        Assertions.assertNotNull(network);
        Assertions.assertNull(network.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        NetworkDTO networkDTO = new NetworkDTO(
                nonExistingId,
                Set.of(),
                Set.of(),
                "Existing Network"
        );

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> networkMapper.mapFrom(networkDTO)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDTOCollectionMapping() {
        Network network = commonService.loadNetwork(1L);
        int users = network.getUsers().size();
        int clusters = network.getClusters().size();

        NetworkDTO dto = networkMapper.mapTo(network);
        int dtoUsers = dto.users().size();
        int dtoClusters = dto.clusters().size();

        network = networkMapper.mapFrom(dto);
        int reconstructedUsers = network.getUsers().size();
        int reconstructedClusters = network.getClusters().size();

        Assertions.assertEquals(users, dtoUsers);
        Assertions.assertEquals(users, reconstructedUsers);
        Assertions.assertEquals(clusters, dtoClusters);
        Assertions.assertEquals(clusters, reconstructedClusters);
    }
}