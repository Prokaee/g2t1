package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface RaspberryPiRepository extends AbstractRepository<RaspberryPi, Long> {
    @EntityGraph(attributePaths = {"sensorStations"})
    Optional<RaspberryPi> findById(Long id);

    @EntityGraph(attributePaths = {"sensorStations"})
    List<RaspberryPi> findAll();

    List<RaspberryPi> findByCluster(Cluster cluster);

    Optional<RaspberryPi> findByGenerateId(Long id);
}
