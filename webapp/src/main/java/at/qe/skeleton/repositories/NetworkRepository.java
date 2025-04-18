package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NetworkRepository extends AbstractRepository<Network, Long> {
    @EntityGraph(attributePaths = {"users", "clusters"})
    Optional<Network> findById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"users", "clusters"})
    List<Network> findAll();

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Network")
    void deleteAll();
}