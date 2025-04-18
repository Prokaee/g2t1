package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Network;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NetworkRepository extends AbstractRepository<Network, Long> {
    @EntityGraph(attributePaths = {"users", "clusters"})
    @Query("SELECT n FROM Network n WHERE n.id = :id")
    Optional<Network> findByIdWithUsersAndClusters(@Param("id") Long id);

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Network")
    void deleteAll();
}