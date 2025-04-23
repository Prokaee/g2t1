package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Song;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface SongRepository extends AbstractRepository<Song, Long> {
    @EntityGraph(attributePaths = {"playlists"})
    Optional<Song> findById(Long id);

    @EntityGraph(attributePaths = {"playlists"})
    List<Song> findAll();
}
