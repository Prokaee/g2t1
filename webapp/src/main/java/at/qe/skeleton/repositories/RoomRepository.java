package at.qe.skeleton.repositories;


import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Room;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends AbstractRepository<Room, Long> {
    @EntityGraph(attributePaths = {"speakers", "sensorStations"})
    Optional<Room> findById(Long id);

    @EntityGraph(attributePaths = {"speakers", "sensorStations"})
    List<Room> findAll();

    Optional<Room> findByName(String name);

    List<Room> findByNightModeEnabled(Boolean nightModeEnabled);

    List<Room> findByBuilding(Building building);

    List<Room> findByCluster(Cluster cluster);
}
