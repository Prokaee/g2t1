package at.qe.skeleton.tests.MapperTests;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.services.ClusterService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.time.LocalTime;
import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class ClusterMapperTest {
    @Autowired
    private ClusterMapper clusterMapper;

    @Autowired
    private ClusterCreateMapper clusterCreateMapper;

    @Autowired
    private ClusterService clusterService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Cluster cluster = clusterService.loadCluster(1L);

        ClusterDTO dto = clusterMapper.mapTo(cluster);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals("Viktor-Franz-Hess-Cluster", dto.name());
        Assertions.assertEquals(1L, cluster.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1L;
        ClusterDTO clusterDTO = new ClusterDTO(
                existingId,
                LocalTime.of(0, 0, 0),
                1L,
                2L,
                1L,
                Set.of(),
                Set.of(),
                "Existing Cluster",
                true,
                true
        );

        Cluster cluster = clusterMapper.mapFrom(clusterDTO);

        Assertions.assertNotNull(cluster);
        Assertions.assertEquals(existingId, cluster.getId());
        Assertions.assertEquals(Set.of(), cluster.getRooms());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        ClusterDTO clusterDTO = new ClusterDTO(
                null,
                LocalTime.of(0, 0, 0),
                1L,
                2L,
                1L,
                Set.of(),
                Set.of(),
                "A brand new Cluster",
                true,
                true
        );

        Cluster cluster = clusterMapper.mapFrom(clusterDTO);

        Assertions.assertNotNull(cluster);
        Assertions.assertNull(cluster.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToCreateDTO() {
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> clusterCreateMapper.mapTo(new Cluster())
        );
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> clusterCreateMapper.mapTo(null)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingCreateDTO() {
        ClusterCreateDTO clusterCreateDTO = new ClusterCreateDTO(
                LocalTime.of(0, 0, 0),
                1L,
                2L,
                1L,
                Set.of(),
                Set.of(),
                "Existing Cluster"
        );

        Cluster cluster = clusterCreateMapper.mapFrom(clusterCreateDTO);

        Assertions.assertNotNull(cluster);
        Assertions.assertNull(cluster.getId());
        Assertions.assertEquals(Set.of(), cluster.getRooms());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewCreateDTO() {
        ClusterCreateDTO clusterCreateDTO = new ClusterCreateDTO(
                LocalTime.of(0, 0, 0),
                1L,
                2L,
                1L,
                Set.of(),
                Set.of(),
                "Existing Cluster"
        );

        Cluster cluster = clusterCreateMapper.mapFrom(clusterCreateDTO);

        Assertions.assertNotNull(cluster);
        Assertions.assertNull(cluster.getId());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 3000L;
        ClusterDTO clusterDTO = new ClusterDTO(
                nonExistingId,
                LocalTime.of(0, 0, 0),
                1L,
                2L,
                1L,
                Set.of(),
                Set.of(),
                "Existing Cluster",
                true,
                true
        );

        Assertions.assertThrows(
                EntityNotFoundException.class, () -> clusterMapper.mapFrom(clusterDTO)
        );
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDTOCollectionMapping() {
        Cluster cluster = clusterService.loadCluster(1L);
        int rooms = cluster.getRooms().size();
        int raspberryPis = cluster.getRaspberryPis().size();

        ClusterDTO dto = clusterMapper.mapTo(cluster);
        int dtoRooms = dto.rooms().size();
        int dtoRaspberryPis = dto.raspberryPis().size();

        cluster = clusterMapper.mapFrom(dto);
        int reconstructed_rooms = cluster.getRooms().size();
        int reconstructedRaspberryPis = cluster.getRaspberryPis().size();

        Assertions.assertEquals(rooms, dtoRooms);
        Assertions.assertEquals(rooms, reconstructed_rooms);
        Assertions.assertEquals(raspberryPis, dtoRaspberryPis);
        Assertions.assertEquals(raspberryPis, reconstructedRaspberryPis);
    }
}