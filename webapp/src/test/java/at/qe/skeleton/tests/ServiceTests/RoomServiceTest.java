package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import jakarta.transaction.Transactional;
import org.apache.catalina.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

import java.util.Collection;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private UserxRepository userxRepository;

    Userx sysAdmin;
    Userx netAdmin;
    Userx netUser;


    @BeforeEach
    public void setup() {
        sysAdmin = userxRepository.findFirstByUsername("admin").get();
        netAdmin = userxRepository.findFirstByUsername("user1").get();
        netUser = userxRepository.findFirstByUsername("user2").get();
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFindAll() {
        assertEquals(roomService.findAll(), roomRepository.findAll());
    }

    @Transactional
    @Test
    @WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
    public void testCreateSuccess() {
        roomRepository.findAll().forEach(room -> roomRepository.delete(room));

        Room room = new Room();
        room.setName("test");
        room.setBuilding(buildingRepository.findByName("Viktor-Franz-Hess-Haus").get());
        room.setCluster(clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get());
        assertDoesNotThrow(() -> roomService.save(room));
        assertTrue(roomRepository.findByName("test").isPresent());
    }

}
