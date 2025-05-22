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

/**
 * Service class for managing playlists, including operations like retrieving,
 * saving, favorizing, saving to collections, and deleting playlists.
 */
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

    /**
     * Retrieves all playlists in the system.
     * Only accessible by users with 'SYSTEM_ADMIN' authority.
     *
     * @return an unmodifiable set containing all playlists
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Playlist> getAllPlaylists() {
        return Set.copyOf(playlistRepository.findAll());
    }

    /**
     * Retrieves all playlists that are visible to the current authenticated user.
     * Playlists for which the user lacks access rights are excluded.
     *
     * @return a set of playlists visible to the user
     */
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

    /**
     * Returns the set of playlists favorized by the currently authenticated user.
     *
     * @return a set of playlists the user has favorized
     */
    public Set<Playlist> getAllFavorizedPlaylistsByUser() {
        Userx user = commonService.getAuthenticatedUser();
        return user.getFavorizedPlaylists();
    }

    /**
     * Returns the set of playlists saved by the currently authenticated user.
     *
     * @return a set of playlists the user has saved
     */
    public Set<Playlist> getSavedPlaylistsOfUser() {
        return commonService.getAuthenticatedUser().getSavedPlaylists();
    }

    /**
     * Saves a playlist to the repository. Performs authorization checks depending on
     * whether the playlist is new or existing.
     * Sets createdBy and updatedBy fields accordingly.
     *
     * @param playlist the playlist to save; must not be null
     * @return the saved playlist instance
     * @throws IllegalArgumentException if playlist is null
     */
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

    /**
     * Adds the given playlist to the favorized playlists of the current user.
     *
     * @param playlist the playlist to favorize; must not be null
     */
    public void favorPlaylist(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToFavorize = commonService.loadPlaylist(playlist.getId());
        currentUser.getFavorizedPlaylists().add(playlistToFavorize);
        playlistToFavorize.getFavorizedByUsers().add(currentUser);
        playlistRepository.save(playlistToFavorize);
        userxRepository.save(currentUser);
    }

    /**
     * Removes the given playlist from the favorized playlists of the current user.
     *
     * @param playlist the playlist to disfavor; must not be null
     */
    public void disfavorPlaylist(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToUnfavorize = commonService.loadPlaylist(playlist.getId());
        currentUser.getFavorizedPlaylists().remove(playlistToUnfavorize);
        playlistToUnfavorize.getFavorizedByUsers().remove(currentUser);
        playlistRepository.save(playlistToUnfavorize);
        userxRepository.save(currentUser);
    }

    /**
     * Adds the given playlist to the saved playlists collection of the current user.
     *
     * @param playlist the playlist to add; must not be null
     */
    public void addPlaylistToSavedCollection(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToAdd = commonService.loadPlaylist(playlist.getId());
        currentUser.getSavedPlaylists().add(playlistToAdd);
        userxRepository.save(currentUser);
    }

    /**
     * Removes the given playlist from the saved playlists collection of the current user.
     *
     * @param playlist the playlist to remove; must not be null
     */
    public void removePlaylistFromSavedCollection(Playlist playlist){
        Userx currentUser = commonService.getAuthenticatedUser();
        Playlist playlistToRemove = commonService.loadPlaylist(playlist.getId());
        currentUser.getSavedPlaylists().remove(playlistToRemove);
        userxRepository.save(currentUser);
    }

    /**
     * Deletes a playlist by its id.
     * Checks authorization before deletion.
     *
     * @param id the id of the playlist to delete; must not be null
     * @throws IllegalArgumentException if id is null
     */
    private void deletePlaylist(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Playlist id cannot be null");
        }
        commonService.loadPlaylist(id, AccessControlOperation.DELETE);
        playlistRepository.deleteById(id);
    }

    /**
     * Deletes the given playlist after clearing its associated songs.
     * Checks authorization before deletion.
     *
     * @param playlist the playlist to delete; must not be null
     * @throws IllegalArgumentException if playlist is null
     */
    public void deletePlaylist(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist cannot be null");
        }
        playlist.getSongs().clear();
        deletePlaylist(playlist.getId());
    }
}