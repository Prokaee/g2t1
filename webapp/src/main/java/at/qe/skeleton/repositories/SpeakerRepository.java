package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;

import java.util.List;
import java.util.Set;

///Repository for Speaker-Model, all methods are implemented by Spring - therefore no testing

public interface SpeakerRepository extends AbstractRepository<Speaker, Long> {

    List<Speaker> findByRoom(Room room);
    Set<Speaker> findAllBySensorStation(SensorStation sensorStation);
}
