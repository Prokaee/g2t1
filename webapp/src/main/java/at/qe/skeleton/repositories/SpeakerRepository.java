package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;

import java.util.List;
import java.util.Set;

/**
 * Repository interface for managing Speaker entities.
 */
public interface SpeakerRepository extends AbstractRepository<Speaker, Long> {
    /**
     * Finds all Speakers associated with a specific SensorStation.
     *
     * @param sensorStation the SensorStation to filter Speakers by
     * @return a Set of Speakers related to the given SensorStation
     */
    Set<Speaker> findAllBySensorStation(SensorStation sensorStation);
}
