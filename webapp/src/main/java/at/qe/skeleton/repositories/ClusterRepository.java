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

/**
 * Repository interface for managing Cluster entities.
 */
public interface ClusterRepository extends AbstractRepository<Cluster, Long> {

    /**
     * Finds a Cluster by its ID, including associated rooms, raspberryPis,
     * network, network users, playlist1, and playlist2.
     *
     * @param id the ID of the Cluster to find
     * @return an Optional containing the Cluster if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users", "playlist1", "playlist2"})
    Optional<Cluster> findById(Long id);

    /**
     * Finds all Clusters, including associated rooms, raspberryPis,
     * network, network users, playlist1, and playlist2.
     *
     * @return a List of all Clusters with their related entities
     */
    @EntityGraph(attributePaths = {"rooms", "raspberryPis", "network", "network.users", "playlist1", "playlist2"})
    List<Cluster> findAll();


    /**
     * Finds all Clusters linked to the given Playlist as playlist1.
     *
     * @param playlist the Playlist entity
     * @return a Set of Clusters associated with playlist2
     */
    @EntityGraph(attributePaths = {"raspberryPis"})
    Set<Cluster> findAllByPlaylist1(Playlist playlist);

    /**
     * Finds all Clusters linked to the given Playlist as playlist2.
     *
     * @param playlist the Playlist entity
     * @return a Set of Clusters associated with playlist2
     */
    @EntityGraph(attributePaths = {"raspberryPis"})
    Set<Cluster> findAllByPlaylist2(Playlist playlist);

    /**
     * Deletes a Cluster by its ID.
     *
     * @param id the ID of the Cluster to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all Cluster entries.
     */
    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();

    /**
     * Finds a Cluster by its name.
     *
     * @param name the name of the Cluster to find
     * @return an Optional containing the Cluster if found, otherwise empty
     */
    Optional<Cluster> findByName(String name);

    /**
     * Finds all Clusters associated with a given Network ID.
     *
     * @param networkId the ID of the Network
     * @return a Collection of Clusters linked to the Network
     */
    Collection<? extends Cluster> findAllByNetwork_Id(Long networkId);
}