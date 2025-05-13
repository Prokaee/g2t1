package at.qe.skeleton.tests.ServiceTests;


import at.qe.skeleton.model.Cluster;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class RaspberryPiServiceTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    RaspberryPiService raspberryPiService;

    @Autowired
    RaspberryPiRepository raspberryPiRepository;

    @Autowired
    ClusterRepository clusterRepository;

    Cluster viktorFranzHessCluster;
    Cluster architekturGebaudeCluster;
    @Autowired
    private CommonService commonService;

    @BeforeEach
    public void beforeEach() {
        viktorFranzHessCluster = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get();
        architekturGebaudeCluster = clusterRepository.findByName("Architektur-Cluster").get();
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void findAll(){
        assertEquals(raspberryPiRepository.findAll(), raspberryPiService.findAll());
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void createRaspberryPiSuccess(){
        RaspberryPi raspberryPi = new RaspberryPi();
        raspberryPi.setCluster(viktorFranzHessCluster);
        assertDoesNotThrow(() -> raspberryPiService.saveRaspberryPi(raspberryPi));
        assertTrue(raspberryPiRepository.findAll().contains(raspberryPi));
        assertTrue(viktorFranzHessCluster.getRaspberryPis().contains(raspberryPi));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_USER")
    public void createRaspberryPiFailure(){
        RaspberryPi raspberryPi = new RaspberryPi();
        raspberryPi.setCluster(architekturGebaudeCluster);
        SecurityException e = assertThrows(SecurityException.class, () -> raspberryPiService.saveRaspberryPi(raspberryPi));
        assertEquals("User user1 is not authorized to load this cluster", e.getMessage());
    }


    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void updateRaspberryPiSuccess(){
        RaspberryPi raspberryPiViktor = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get().getRaspberryPis().stream().findFirst().get();
        RaspberryPi updatedRaspberryPi = new RaspberryPi();
        updatedRaspberryPi.setId(raspberryPiViktor.getId());
        updatedRaspberryPi.setGenerateId(raspberryPiViktor.getGenerateId());
        updatedRaspberryPi.setIpAddress(raspberryPiViktor.getIpAddress());
        updatedRaspberryPi.setSensorStations(raspberryPiViktor.getSensorStations());
        updatedRaspberryPi.setCluster(architekturGebaudeCluster);
        assertDoesNotThrow(() -> raspberryPiService.saveRaspberryPi(updatedRaspberryPi));
        assertFalse(commonService.loadCluster(viktorFranzHessCluster.getId()).getRaspberryPis().contains(updatedRaspberryPi));
        assertEquals(architekturGebaudeCluster, raspberryPiRepository.findById(updatedRaspberryPi.getId()).get().getCluster());
        assertTrue(architekturGebaudeCluster.getRaspberryPis().contains(raspberryPiViktor));
    }


    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void deleteRaspberryPiSuccess(){
        RaspberryPi raspberryPiViktor = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get().getRaspberryPis().stream().findFirst().get();
        assertDoesNotThrow(() -> raspberryPiService.deleteRaspberryPi(raspberryPiViktor));
        assertFalse(raspberryPiRepository.findAll().contains(raspberryPiViktor));
        assertFalse(architekturGebaudeCluster.getRaspberryPis().contains(raspberryPiViktor));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_USER")
    public void testGetAllVisibleRaspberryPis(){
        Set<RaspberryPi> raspberryPis = clusterRepository.findByName("Viktor-Franz-Hess-Cluster").get().getRaspberryPis();
        raspberryPis.addAll(clusterRepository.findByName("Bauingenieur-Cluster").get().getRaspberryPis());
        assertEquals(raspberryPis, raspberryPiService.getAllVisibleRaspberryPis());
    }

    @Test
    @Transactional
    public void testArtificialPermissions(){
        RaspberryPi raspberryPi = raspberryPiRepository.findAll().stream().findFirst().get();
        raspberryPiService.registerRaspberryPi(raspberryPi.getGenerateId(), "0.0.0.0");
        assertEquals(Set.of(UserxRole.SYSTEM_ADMIN), commonService.getAuthenticatedUser().getRoles());
    }
}
