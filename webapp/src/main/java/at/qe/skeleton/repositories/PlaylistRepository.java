package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Playlist entities.
 */
public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {
    /**
     * Finds a Playlist by its ID including its songs and creator.
     *
     * @param id the ID of the Playlist to find
     * @return an Optional containing the Playlist if found, otherwise empty
     */
    @EntityGraph(attributePaths = {"songs", "createdBy"})
    Optional<Playlist> findById(Long id);

    /**
     * Finds all Playlists including their songs and creators.
     *
     * @return a List of all Playlists with their related songs and creators
     */
    @EntityGraph(attributePaths = {"songs", "createdBy"})
    List<Playlist> findAll();

    /**
     * Deletes a Playlist by its ID.
     *
     * @param id the ID of the Playlist to delete
     */
    @Modifying
    void deleteById(Long id);

    /**
     * Deletes all Playlist entries.
     */
    @Modifying
    @Query("DELETE FROM Playlist")
    void deleteAll();

    List<Playlist> findAllBySongsContains(Song song);
}