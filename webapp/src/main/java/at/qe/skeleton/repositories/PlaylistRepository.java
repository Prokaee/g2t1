package at.qe.skeleton.repositories;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {
    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Playlist")
    void deleteAll();
}