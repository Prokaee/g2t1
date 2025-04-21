package at.qe.skeleton.tests.RepositoryTests;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class BuildingRepositoryTest {
    @Autowired
    BuildingRepository buildingRepository;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    SpeakerRepository speakerRepository;

    Building building;
    Room room1;
    Room room2;
    Speaker speaker1;
    Speaker speaker2;

    @BeforeEach
    public void beforeEach() {
        building = new Building();
        room1 = new Room();
        room2 = new Room();
        speaker1 = new Speaker();
        speaker2 = new Speaker();
        System.out.println(buildingRepository.findAll());
    }

    @Test
    public void testChainDelete() {
        building.setName("building");
        buildingRepository.save(building);

        room1.setName("room1");
        room2.setName("room2");
        room1.setBuilding(building);
        room2.setBuilding(building);
        roomRepository.save(room1);
        roomRepository.save(room2);

        building.setRooms(Set.of(room1,room2));
        buildingRepository.save(building);


        room1.setSpeakers(Set.of(speaker1));
        room2.setSpeakers(Set.of(speaker2));

        speaker1.setRoom(room1);
        speaker2.setRoom(room2);

        buildingRepository.save(building);

        speakerRepository.save(speaker1);
        speakerRepository.save(speaker2);

        buildingRepository.delete(building);

        assertTrue(roomRepository.findAll().isEmpty());
        assertTrue(speakerRepository.findAll().isEmpty());
    }
}
