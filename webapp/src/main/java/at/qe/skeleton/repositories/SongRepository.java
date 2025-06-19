package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Song;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Song entities.
 */
public interface SongRepository extends AbstractRepository<Song, Long> {
    /**
     * Finds a Song by its ID including the playlists it belongs to.
     *
     * @param id the ID of the Song to find
     * @return an Optional containing the Song if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"playlists"})
    Optional<Song> findById(Long id);

    /**
     * Finds all Songs including their associated playlists.
     *
     * @return a List of all Songs with their related playlists
     */
    @EntityGraph(attributePaths = {"playlists"})
    List<Song> findAll();
}
