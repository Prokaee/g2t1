package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import jakarta.persistence.Entity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link Userx} entities.
 *
 * This class is part of the skeleton project provided for students of the
* course "Software Engineering" offered by Innsbruck University.
 */
public interface UserxRepository extends AbstractRepository<Userx, Long> {
    /**
     * Finds a Userx by its ID including associated networks, roles, and playlists created by the user.
     *
     * @param id the ID of the Userx to find
     * @return an Optional containing the Userx if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"networks", "roles", "createdPlaylists"})
    Optional<Userx> findById(Long id);

    /**
     * Finds all Userx entities including their networks and roles.
     *
     * @return a List of all Userx with their associated networks and roles
     */
    @EntityGraph(attributePaths = {"networks", "roles"})
    List<Userx> findAll();

    /**
     * Finds the first Userx by username including associated networks and roles.
     *
     * @param username the username of the Userx to find
     * @return an Optional containing the Userx if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"networks", "roles"})
    Optional<Userx> findFirstByUsername(String username);

    /**
     * Checks if a Userx with the given username exists.
     *
     * @param username the username to check for existence
     * @return true if a Userx with the username exists, false otherwise
     */
    boolean existsByUsername(String username);
}
