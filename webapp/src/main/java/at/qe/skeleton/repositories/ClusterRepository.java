package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ClusterRepository extends AbstractRepository<Cluster, Long> {
    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users", "playlist1", "playlist2"})
    Optional<Cluster> findById(Long id);

    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users", "playlist1", "playlist2"})
    List<Cluster> findAll();

    Set<Cluster> findAllByPlaylist1(Playlist playlist);
    Set<Cluster> findAllByPlaylist2(Playlist playlist);

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();

    Optional<Cluster> findByName(String name);

    Collection<? extends Cluster> findAllByNetwork_Id(Long networkId);
}