package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Playlist;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Building entities.
 */
public interface BuildingRepository extends AbstractRepository<Building, Long> {
    /**
     * Finds a Building by its ID, including its associated rooms.
     *
     * @param id the ID of the Building to find
     * @return an Optional containing the Building if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"rooms"})
    Optional<Building> findById(Long id);

    /**
     * Finds all Buildings, including their associated rooms.
     *
     * @return a List of all Buildings with their rooms
     */
    @EntityGraph(attributePaths = {"rooms"})
    List<Building> findAll();

    /**
     * Finds a Building by its name.
     *
     * @param name the name of the Building to find
     * @return an Optional containing the Building if found, otherwise empty
     */
    Optional<Building> findByName(String name);

    /**
     * Deletes a Building by its ID.
     *
     * @param id the ID of the Building to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all entries from the Cluster table.
     * Note: This query affects all Cluster entities.
     */
    @Modifying
    @Query("DELETE FROM Building")
    void deleteAll();
}
