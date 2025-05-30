package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Song;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing RaspberryPi entities.
 */
public interface RaspberryPiRepository extends AbstractRepository<RaspberryPi, Long> {
    /**
     * Finds a RaspberryPi by its ID including its sensor stations and associated cluster.
     *
     * @param id the ID of the RaspberryPi to find
     * @return an Optional containing the RaspberryPi if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"sensorStations", "cluster"})
    Optional<RaspberryPi> findById(Long id);

    /**
     * Finds all RaspberryPis including their sensor stations and associated clusters.
     *
     * @return a List of all RaspberryPis with their related sensor stations and clusters
     */
    @EntityGraph(attributePaths = {"sensorStations", "cluster"})
    List<RaspberryPi> findAll();

    /**
     * Finds all RaspberryPis belonging to a specific Cluster.
     *
     * @param cluster the Cluster to filter RaspberryPis by
     * @return a List of RaspberryPis associated with the given Cluster
     */
    List<RaspberryPi> findByCluster(Cluster cluster);

    /**
     * Finds a RaspberryPi by its generated ID including sensor stations, cluster, and the cluster's rooms.
     *
     * @param id the generated ID of the RaspberryPi to find
     * @return an Optional containing the RaspberryPi if found, otherwise empty
     */
    @Query("SELECT rp FROM RaspberryPi rp WHERE rp.generateId = :id")
    @EntityGraph(attributePaths = {"sensorStations", "cluster", "cluster.rooms"})
    Optional<RaspberryPi> findByGenerateId(@Param("id") Long id);

    /**
     * Deletes a RaspberryPi by its ID.
     *
     * @param id the ID of the RaspberryPi to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all RaspberryPis.
     */
    @Modifying
    @Query("DELETE FROM RaspberryPi")
    void deleteAll();
}
