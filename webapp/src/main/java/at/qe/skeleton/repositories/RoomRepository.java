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

public interface RoomRepository extends AbstractRepository<Room, Long> {
    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    Optional<Room> findById(Long id);

    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    List<Room> findAll();

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();

    @EntityGraph(attributePaths = {"building", "speakers", "sensorStations"})
    Optional<Room> findByName(String name);

    List<Room> findByNightModeEnabled(Boolean nightModeEnabled);

    List<Room> findByBuilding(Building building);

    List<Room> findByCluster(Cluster cluster);
}
