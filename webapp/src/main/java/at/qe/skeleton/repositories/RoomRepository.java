package at.qe.skeleton.repositories;


import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Room;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Room entities.
 */
public interface RoomRepository extends AbstractRepository<Room, Long> {

    /**
     * Finds a Room by its ID including its building, speakers, and sensor stations.
     *
     * @param id the ID of the Room to find
     * @return an Optional containing the Room if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    Optional<Room> findById(Long id);

    /**
     * Finds all Rooms including their buildings, speakers, and sensor stations.
     *
     * @return a List of all Rooms with their related buildings, speakers, and sensor stations
     */
    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    List<Room> findAll();

    /**
     * Deletes a Room by its ID.
     *
     * @param id the ID of the Room to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all Room entries.
     */
    @Modifying
    @Query("DELETE FROM Room")
    void deleteAll();

    /**
     * Finds a Room by its name including its building, speakers, and sensor stations.
     *
     * @param name the name of the Room to find
     * @return an Optional containing the Room if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    Optional<Room> findByName(String name);
}
