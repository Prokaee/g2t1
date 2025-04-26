package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClusterRepository extends AbstractRepository<Cluster, Long> {
    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users"})
    Optional<Cluster> findById(Long id);

    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users"})
    List<Cluster> findAll();

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();

    Optional<Cluster> findByName(String name);

    Collection<? extends Cluster> findAllByNetwork_Id(Long networkId);
}