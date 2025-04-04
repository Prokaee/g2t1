package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;

import java.util.Optional;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long>{
    Optional<Playlist> getPlaylistByTitle(String title);
}
