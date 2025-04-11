package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final CommonService commonService;

    @Autowired
    public PlaylistService(PlaylistRepository playlistRepository, CommonService commonService) {
        this.playlistRepository = playlistRepository;
        this.commonService = commonService;
    }

    public Set<Playlist> getAllPlaylists() {
        return Set.copyOf(playlistRepository.findAll());
    }

    public Playlist loadPlaylist(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Playlist id cannot be null");
        }
        return playlistRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Playlist with id " + id + " not found"));
    }

    public Playlist savePlaylist(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }

        Userx currentUser = commonService.getAuthenticatedUser();
        if (playlist.isNew()) {
            playlist.setCreatedBy(currentUser);
        }
        playlist.setUpdatedBy(currentUser);

        return playlistRepository.save(playlist);
    }

    public void deletePlaylist(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Playlist id cannot be null");
        }
        playlistRepository.deleteById(id);
    }

    public void deletePlaylist(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }
        deletePlaylist(playlist.getId());
    }

    public void deleteAllPlaylists() {
        playlistRepository.deleteAll();
    }
}