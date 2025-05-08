package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SpeakerServiceTest {
    @Autowired
    private SpeakerService speakerService;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private CommonService commonService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private BuildingRepository buildingRepository;

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void testFindAll(){
        assertEquals(speakerRepository.findAll(), speakerService.findAll());
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testCreateSpeakerSuccess(){
        Speaker speaker = new Speaker();
        Room hsa = roomRepository.findByName("HSA").get();
        SensorStation hsaSensor = hsa.getSensorStations().stream().findFirst().get();

        speaker.setRoom(hsa);
        speaker.setSensorStation(hsaSensor);

        assertDoesNotThrow(() -> speakerService.saveSpeaker(speaker));

        assertTrue(speakerRepository.findAll().contains(speaker));

        entityManager.flush(); // Refreshing the Persistence-Context on the Object Layer
        entityManager.clear();

        hsa = roomRepository.findByName("HSA").get();
        assertTrue(hsa.getSpeakers().contains(speaker));

        hsaSensor = hsa.getSensorStations().stream().findFirst().get();
        assertTrue(hsaSensor.getSpeakers().contains(speaker));

        assertEquals(speaker.getRoom(), hsa);
        assertEquals(speaker.getSensorStation(), hsaSensor);
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void testUpdateSpeakerSuccess(){
        Speaker speaker = speakerRepository.findById(1L).get();
        Room rr14 = roomRepository.findByName("RR-14").get();
        SensorStation rr14Sensor = rr14.getSensorStations().stream().findFirst().get();

        Speaker updateSpeaker = new Speaker();
        updateSpeaker.setId(speaker.getId());
        updateSpeaker.setRoom(rr14);
        updateSpeaker.setSensorStation(rr14Sensor);

        System.out.println(speakerRepository.findAll());

        assertDoesNotThrow(() -> speakerService.saveSpeaker(updateSpeaker));
        assertTrue(rr14Sensor.getSpeakers().contains(updateSpeaker));
        assertTrue(rr14.getSpeakers().contains(updateSpeaker));
        assertEquals(speaker.getRoom(), rr14);
        assertEquals(speaker.getSensorStation(), rr14Sensor);
        assertFalse(roomRepository.findByName("HSA").get().getSpeakers().contains(speaker));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = "SYSTEM_ADMIN")
    public void testDeleteSpeakerSuccess(){
        Speaker speaker = speakerRepository.findById(1L).get();
        assertDoesNotThrow(() -> speakerService.deleteSpeaker(speaker));
        assertFalse(speakerRepository.findAll().contains(speaker));
        assertFalse(roomRepository.findByName("HSA").get().getSpeakers().contains(speaker));
    }

    @Test
    @Transactional
    @WithMockUser(username = "user1", authorities = "NET_ADMIN")
    public void testGetAllVisibleSpeakers(){
        Set<Speaker> speakers = roomRepository.findByName("HSA").get().getSpeakers();
        speakers.addAll(roomRepository.findByName("HSB").get().getSpeakers());
        speakers.addAll(roomRepository.findByName("Gr-HS").get().getSpeakers());
        assertEquals(speakers, speakerService.getAllVisibleSpeakers());
    }


}
