package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing SensorStation entities.
 */
public interface SensorStationRepository extends AbstractRepository<SensorStation, Long> {
    /**
     * Finds a SensorStation by its ID including its speakers, associated room, and the room's cluster.
     *
     * @param id the ID of the SensorStation to find
     * @return an Optional containing the SensorStation if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"speakers", "room", "room.cluster"})
    Optional<SensorStation> findById(Long id);

    /**
     * Finds all SensorStations including their speakers and associated rooms.
     *
     * @return a List of all SensorStations with their related speakers and rooms
     */
    @EntityGraph(attributePaths = {"speakers", "room"})
    List<SensorStation> findAll();
}
