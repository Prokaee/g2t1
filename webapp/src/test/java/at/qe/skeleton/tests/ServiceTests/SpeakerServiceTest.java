package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class SpeakerServiceTest {
    @Autowired
    SpeakerService speakerService;

    @Autowired
    SpeakerRepository speakerRepository;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    CommonService commonService;

    @Autowired
    private BuildingRepository buildingRepository;

    Speaker speaker;
    Room room;
    Building building;


    @BeforeEach
    public void beforeEach() {
        speaker = new Speaker();
        building = new Building();
        room = new Room();

        room.setName("Test Room");
        building.setName("Test Building");
        room.setBuilding(building);

        buildingRepository.save(building);
        roomRepository.save(room);

        building.getRooms().add(room);
        buildingRepository.save(building);

        speaker.setRoom(room);
        speakerRepository.save(speaker);

        room.getSpeakers().add(speaker);
        roomRepository.save(room);
    }

    @AfterEach
    public void afterEach() {
        buildingRepository.delete(building);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void findAllSuccess() {
        assertEquals(List.of(speaker), speakerService.findAll());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void loadSpeakersSuccess() {
        assertEquals(speaker, commonService.loadSpeaker(speakerRepository.findAll().getFirst().getId()));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void loadSpeakersFailure() {
        Long id = speakerRepository.findAll().getFirst().getId();
        buildingRepository.delete(building);
        assertThrows(EntityNotFoundException.class, () -> commonService.loadSpeaker(id));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void createSpeakerSuccess() {
        Speaker newSpeaker = new Speaker();
        newSpeaker.setRoom(room);
        speakerService.saveSpeaker(newSpeaker);
        Room updatedRoom = roomRepository.findAll().getFirst();
        assertTrue(roomRepository.findAll().getFirst().getSpeakers().contains(newSpeaker));
        assertEquals(2, speakerRepository.findAll().size());
    }


    
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void updateSpeakerSuccess() {
        Room newRoom = new Room();
        newRoom.setName("Test Room2");
        building.getRooms().add(newRoom);
        buildingRepository.save(building);
        newRoom.setBuilding(building);
        roomRepository.save(newRoom);

        speakerRepository.save(speaker);

        Long roomId = roomRepository.findAll().stream().filter(r -> r.getName().equals("Test Room2")).toList().getFirst().getId();

        speaker.setRoom(newRoom);

        speakerService.saveSpeaker(speaker);

        assertTrue(roomRepository.findById(roomId).get().getSpeakers().contains(speaker));
        assertEquals(newRoom, speakerRepository.findAll().getFirst().getRoom());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void deleteSpeakerSuccess() {
        assertDoesNotThrow(() -> speakerService.deleteSpeaker(speaker));
        assertTrue(speakerRepository.findById(speaker.getId()).isEmpty());
        assertFalse(roomRepository.findByName("Test Room").get().getSpeakers().contains(speaker));
    }


}
