package at.qe.skeleton.repositories;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {

    void deleteById(Long id);
}