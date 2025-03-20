package at.qe.skeleton.repositories;


import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

///Repository for Room-Model, all methods are implemented by Spring - therefore no testing

public interface RoomRepository extends AbstractRepository<Room, Long> {

    Optional<Room> findByName(String name);

    List<Room> findByNightModeEnabled(Boolean nightModeEnabled);

    List<Room> findByBuilding(Building building);

    List<Room> findByCluster(Cluster cluster);
}
