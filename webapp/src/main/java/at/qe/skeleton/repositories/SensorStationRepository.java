package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface SensorStationRepository extends AbstractRepository<SensorStation, Long> {
    @EntityGraph(attributePaths = {"speakers"})
    Optional<SensorStation> findById(Long id);

    @EntityGraph(attributePaths = {"speakers"})
    List<SensorStation> findAll();

    List<SensorStation> findByRoom(Room room);

    List<SensorStation> findByRaspberryPi(RaspberryPi raspberryPi);

}
