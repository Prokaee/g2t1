package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
/**
 * Repository interface for managing Network entities.
 */
public interface NetworkRepository extends AbstractRepository<Network, Long> {
    /**
     * Finds a Network by its ID including associated users.
     *
     * @param id the ID of the Network to find
     * @return an Optional containing the Network if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"users"})
    Optional<Network> findById(@Param("id") Long id);

    /**
     * Finds all Networks including associated users.
     *
     * @return a List of all Networks with their related users
     */
    @EntityGraph(attributePaths = {"users"})
    List<Network> findAll();

    /**
     * Deletes a Network by its ID.
     *
     * @param id the ID of the Network to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all Network entries.
     */
    @Modifying
    @Query("DELETE FROM Network")
    void deleteAll();
}