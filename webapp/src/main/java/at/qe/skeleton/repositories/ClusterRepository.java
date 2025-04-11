package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ClusterRepository extends AbstractRepository<Cluster, Long> {

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();
}