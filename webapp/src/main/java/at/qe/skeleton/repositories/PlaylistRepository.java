package at.qe.skeleton.repositories;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {

    @Modifying
    @Transactional
    void deleteById(Long id);

    @Modifying
    @Transactional
    @Query("DELETE FROM Playlist")
    void deleteAll();
}