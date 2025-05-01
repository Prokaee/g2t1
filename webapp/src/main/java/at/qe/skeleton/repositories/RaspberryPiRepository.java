package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RaspberryPiRepository extends AbstractRepository<RaspberryPi, Long> {
    @EntityGraph(attributePaths = {"sensorStations", "cluster"})
    Optional<RaspberryPi> findById(Long id);

    @EntityGraph(attributePaths = {"sensorStations", "cluster"})
    List<RaspberryPi> findAll();

    List<RaspberryPi> findByCluster(Cluster cluster);

    @Query("SELECT rp FROM RaspberryPi rp WHERE rp.generateId = :id")
    @EntityGraph(attributePaths = {"sensorStations", "cluster", "cluster.rooms"})
    Optional<RaspberryPi> findByGenerateId(@Param("id") Long id);

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();
}
