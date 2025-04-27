package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final CommonService commonService;
    private final UserxRepository userxRepository;

    @Autowired
    public PlaylistService(PlaylistRepository playlistRepository, CommonService commonService, UserxRepository userxRepository) {
        this.playlistRepository = playlistRepository;
        this.commonService = commonService;
        this.userxRepository = userxRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Playlist> getAllPlaylists() {
        return Set.copyOf(playlistRepository.findAll());
    }

    public Set<Playlist> getAllVisiblePlaylists() {
        Set<Playlist> visiblePlaylists = new HashSet<>();
        Set<Playlist> allPlaylists = new HashSet<>(playlistRepository.findAll());
        allPlaylists.forEach(playlist -> {
            try{
                commonService.loadPlaylist(playlist.getId());
                visiblePlaylists.add(playlist);
            }
            catch (SecurityException ignored){

            }
        });
        return visiblePlaylists;
    }

    public Set<Playlist> getAllFavorizedPlaylistsByUser() {
        Userx user = commonService.getAuthenticatedUser();
        return user.getFavorizedPlaylists();
    }

    public Set<Playlist> getSavedPlaylistsOfUser() {
        return commonService.getAuthenticatedUser().getSavedPlaylists();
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

    public void favorPlaylist(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToFavorize = commonService.loadPlaylist(playlist.getId());
        currentUser.getFavorizedPlaylists().add(playlistToFavorize);
        playlistToFavorize.getFavorizedByUsers().add(currentUser);
        playlistRepository.save(playlistToFavorize);
        userxRepository.save(currentUser);
    }

    public void disfavorPlaylist(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToUnfavorize = commonService.loadPlaylist(playlist.getId());
        currentUser.getFavorizedPlaylists().remove(playlistToUnfavorize);
        playlistToUnfavorize.getFavorizedByUsers().remove(currentUser);
        playlistRepository.save(playlistToUnfavorize);
        userxRepository.save(currentUser);
    }

    public void addPlaylistToSavedCollection(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToAdd = commonService.loadPlaylist(playlist.getId());
        currentUser.getSavedPlaylists().add(playlistToAdd);
        userxRepository.save(currentUser);
    }

    public void removePlaylistFromSavedCollection(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToRemove = commonService.loadPlaylist(playlist.getId());
        currentUser.getSavedPlaylists().remove(playlistToRemove);
        userxRepository.save(currentUser);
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