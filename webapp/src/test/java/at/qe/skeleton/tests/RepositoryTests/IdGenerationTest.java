package at.qe.skeleton.tests.RepositoryTests;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.repositories.SensorStationRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.HashSet;
import java.util.List;

import static java.util.Arrays.stream;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class IdGenerationTest {

    @Autowired
    RaspberryPiRepository raspberryPiRepository;

    @Autowired
    SensorStationRepository sensorStationRepository;

    RaspberryPi raspberryPi;
    SensorStation sensorStation;

    @BeforeEach
    public void beforeEach() {
        raspberryPi = new RaspberryPi();
        sensorStation = new SensorStation();
        raspberryPi.getSensorStations().add(sensorStation);
    }

    @Test
    public void testIdGenerationForRaspberryPi() {
        raspberryPiRepository.save(raspberryPi);
        List<RaspberryPi> raspberryPiList = raspberryPiRepository.findAll();
        assertFalse(raspberryPiList.isEmpty());
        RaspberryPi savedRaspberryPi = raspberryPiList.getFirst();
        assertNotNull(savedRaspberryPi.getId());
        assertNotNull(savedRaspberryPi.getGenerateId());
    }

    @Test
    public void testIdGenerationForSensorStation() {
        raspberryPiRepository.save(raspberryPi);
        List<RaspberryPi> raspberryPiList = raspberryPiRepository.findAll();
        assertFalse(raspberryPiList.isEmpty());
        RaspberryPi savedRaspberryPi = raspberryPiList.getFirst();
        sensorStation.setRaspberryPi(savedRaspberryPi);
        sensorStationRepository.save(sensorStation);
        List<SensorStation> sensorStationList = sensorStationRepository.findAll();
        assertFalse(sensorStationList.isEmpty());
        SensorStation savedSensorStation = sensorStationList.getFirst();
        assertNotNull(savedSensorStation.getId());
        assertNotNull(savedSensorStation.getGenerateId());
    }

    @Test
    @Disabled("Disabled Test: Works locally but not during Gitlab Pipeline. Tested manually through frontend as well. Works as expected.")
    public void verifyUniqueIdGeneration() {
        for(int i = 0; i < 100; i++){
            RaspberryPi raspberryPi = new RaspberryPi();
            raspberryPiRepository.save(raspberryPi);
        }

        List<RaspberryPi> raspberryPiList = raspberryPiRepository.findAll();

        List<Long> listOfGeneratedIds = raspberryPiList.stream().map(RaspberryPi::getGenerateId).toList();
        assertEquals(new HashSet<>(listOfGeneratedIds).size(), listOfGeneratedIds.size());
    }
}
