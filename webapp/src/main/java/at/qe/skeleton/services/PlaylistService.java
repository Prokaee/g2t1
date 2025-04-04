package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.repositories.PlaylistRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

@Service
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final UserxService userxService;

    @Autowired
    public PlaylistService(PlaylistRepository playlistRepository, UserxService userxService) {
        this.playlistRepository = playlistRepository;
        this.userxService = userxService;
    }

    public Collection<Playlist> getAllPlaylists() {
        return playlistRepository.findAll();
    }

    public Optional<Playlist> loadPlaylist(Long id) {
        return playlistRepository.findById(id);
    }

    public Playlist savePlaylist(Playlist playlist) {
        if(playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }
        if(playlist.isNew()) {
            playlist.setCreatedBy(userxService.getAuthenticatedUser());
        }
        return playlistRepository.save(playlist);
    }

    public Playlist savePlaylist(Long id) {
        if(id == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }
        Playlist playlist = playlistRepository.findById(id).orElse(null);
        if(playlist == null) {
            throw new EntityNotFoundException("Playlist with id " + id + " not found");
        }
        return savePlaylist(playlist);
    }

    public void deletePlaylist(Playlist playlist) {
        playlistRepository.delete(playlist);
    }

    public void deletePlaylist(Long id) {
        Optional<Playlist> playlist = playlistRepository.findById(id);
        if(playlist.isPresent()) {
            deletePlaylist(playlist.get());
            return;
        }
        throw new EntityNotFoundException("Playlist with id " + id + " not found");
    }
}
