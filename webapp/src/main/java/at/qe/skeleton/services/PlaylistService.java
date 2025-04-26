package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Playlist> getAllPlaylists() {
        return Set.copyOf(playlistRepository.findAll());
    }

    public Playlist savePlaylist(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }

        Userx currentUser = commonService.getAuthenticatedUser();
        if (playlist.isNew()) {
            commonService.authorizeCreateOperation(playlist);
            playlist.setCreatedBy(currentUser);
        }
        else{
            commonService.loadPlaylist(playlist.getId(),AccessControlOperation.UPDATE);
        }
        playlist.setUpdatedBy(currentUser);

        return playlistRepository.save(playlist);
    }

    private void deletePlaylist(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Playlist id cannot be null");
        }
        commonService.loadPlaylist(id, AccessControlOperation.DELETE);
        playlistRepository.deleteById(id);
    }

    public void deletePlaylist(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }
        playlist.getSongs().clear();
        deletePlaylist(playlist.getId());
    }
}