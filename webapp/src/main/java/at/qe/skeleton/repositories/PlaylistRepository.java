package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {
    @EntityGraph(attributePaths = {"songs", "createdBy"})
    Optional<Playlist> findById(Long id);

    @EntityGraph(attributePaths = {"songs", "createdBy"})
    List<Playlist> findAll();

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Playlist")
    void deleteAll();
}