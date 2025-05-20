package at.qe.skeleton.services;

import at.qe.skeleton.dtos.PlaybackStateFrontendDTO;
import at.qe.skeleton.dtos.PlaybackStateRaspberryPiDTO;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import at.qe.skeleton.monitors.updaters.WebappUpdater;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.repositories.RoomRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Service to manage Cluster entities, including creation, update, retrieval, and deletion.
 * Manages relationships with Rooms and RaspberryPis and enforces access control.
 */
@Service
@Transactional
public class ClusterService {

    private final ClusterRepository clusterRepository;
    private final CommonService commonService;
    private final RoomRepository roomRepository;
    private final RaspberryPiRepository raspberryPiRepository;
    private final WebappUpdater webappUpdater;
    private final ExceptionLogger exceptionLogger;


    @Autowired
    public ClusterService(ClusterRepository clusterRepository, CommonService commonService, RoomRepository roomRepository, RaspberryPiRepository raspberryPiRepository, WebappUpdater webappUpdater, ExceptionLogger exceptionLogger) {
        this.clusterRepository = clusterRepository;
        this.commonService = commonService;
        this.roomRepository = roomRepository;
        this.raspberryPiRepository = raspberryPiRepository;
        this.webappUpdater = webappUpdater;
        this.exceptionLogger = exceptionLogger;
    }

    /**
     * Returns all clusters.
     * Requires SYSTEM_ADMIN authority.
     *
     * @return all clusters as a set
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Cluster> getAllClusters() {
        return Set.copyOf(clusterRepository.findAll());
    }

    /**
     * Returns all clusters belonging to the specified network.
     *
     * @param networkId the network ID
     * @return clusters of the network, or empty set if networkId is null
     */
    public Set<Cluster> getAllClustersByNetwork(Long networkId) {
        if (networkId == null) {
            return Set.of();
        }
        return Set.copyOf(clusterRepository.findAllByNetwork_Id(networkId));
    }

    /**
     * Returns all clusters accessible by the given user.
     *
     * @param userId the user ID
     * @return clusters accessible by the user, or empty set if userId is null
     */
    public Set<Cluster> getAllClustersByUser(Long userId) {
        if (userId == null) {
            return Set.of();
        }
        Userx user = commonService.loadUser(userId);
        Set<Network> networks = user.getNetworks();
        return Set.copyOf(networks.stream()
                .map(network -> getAllClustersByNetwork(network.getId()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet()));
    }

    /**
     * Saves or updates a cluster.
     * Handles creation metadata and cleans up removed rooms and RaspberryPis.
     *
     * @param cluster the cluster to save
     * @return the saved cluster
     * @throws IllegalArgumentException if cluster is null
     */
    public Cluster saveCluster(Cluster cluster) {
        if(cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }
        Userx currentUser = commonService.getAuthenticatedUser();
        if (cluster.isNew()) {
            cluster.setCreatedBy(currentUser);
            commonService.authorizeCreateOperation(cluster);
        }
        else {
            commonService.loadCluster(cluster.getId(), AccessControlOperation.UPDATE);
            Cluster oldCluster = (Cluster) commonService.loadFresh(commonService::loadCluster, cluster.getId());

            Set<Room> removedRooms = new HashSet<>(oldCluster.getRooms());
            removedRooms.removeAll(cluster.getRooms());
            removedRooms.forEach(room -> {
                room.setCluster(null);
                roomRepository.save(room);
            });

            Set<RaspberryPi> removedRaspberryPis = new HashSet<>(oldCluster.getRaspberryPis());
            removedRaspberryPis.removeAll(cluster.getRaspberryPis());
            removedRaspberryPis.forEach(raspberryPi -> {
                raspberryPi.setCluster(null);
                raspberryPiRepository.save(raspberryPi);
            });
        }

        cluster.setUpdatedBy(currentUser);

        cluster.setRooms(
                cluster.getRooms().stream()
                        .map(room -> roomRepository.findById(room.getId()).orElseThrow())
                        .peek(room -> room.setCluster(cluster))
                        .collect(Collectors.toSet())
        );

        cluster.setRaspberryPis(
                cluster.getRaspberryPis().stream()
                        .map(raspberryPi -> raspberryPiRepository.findById(raspberryPi.getId()).orElseThrow())
                        .peek(raspberryPi -> raspberryPi.setCluster(cluster))
                        .collect(Collectors.toSet())
        );
        return clusterRepository.save(cluster);
    }

    /**
     * Deletes a cluster by its ID after authorization.
     *
     * @param id the cluster ID
     * @throws IllegalArgumentException if id is null
     */
    private void deleteCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Cluster id cannot be null");
        }
        //load cluster to verify action
        commonService.loadCluster(id, AccessControlOperation.DELETE);
        clusterRepository.deleteById(id);
    }

    /**
     * Deletes a cluster, removing all links to rooms and RaspberryPis beforehand.
     *
     * @param cluster the cluster to delete
     * @throws IllegalArgumentException if cluster is null
     * @throws IllegalStateException    if cluster's network is null
     */
    public void deleteCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }
        if (cluster.getNetwork() == null) {
            throw new IllegalStateException("Network cannot be null");
        }

        for (Room room : cluster.getRooms()) {
            room.setCluster(null);
            roomRepository.save(room);
        }

        cluster.getRooms().forEach(r -> {
        });
        cluster.getRaspberryPis().forEach(rp -> {
            rp.setCluster(null);
            raspberryPiRepository.save(rp);
        });

        deleteCluster(cluster.getId());
    }

    /**
     * Merges two clusters by moving all rooms and RaspberryPis from the second cluster into the first,
     * then deletes the second cluster.
     *
     * @param id1 target cluster ID to merge into
     * @param id2 source cluster ID to merge from
     * @return the merged cluster (id1)
     * @throws IllegalArgumentException if either id is null
     */
    public Cluster mergeClusters(Long id1, Long id2) {
        if (id1 == null || id2 == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }

        Cluster intoCluster = commonService.loadCluster(id1, AccessControlOperation.UPDATE);
        Cluster fromCluster = commonService.loadCluster(id2, AccessControlOperation.UPDATE);

        intoCluster.setUpdatedBy(commonService.getAuthenticatedUser());
        intoCluster.getRooms().addAll(fromCluster.getRooms());
        intoCluster.getRaspberryPis().addAll(fromCluster.getRaspberryPis());

        intoCluster.getRaspberryPis().forEach(raspberryPi -> raspberryPi.setCluster(intoCluster));
        intoCluster.getRooms().forEach(room -> room.setCluster(intoCluster));
        Cluster result = saveCluster(intoCluster);

        deleteCluster(fromCluster.getId());
        return result;
    }

    /**
     * Splits a cluster by saving the provided splitCluster and removing its rooms and RaspberryPis
     * from the original cluster.
     *
     * @param id the original cluster ID
     * @param splitCluster cluster containing rooms and RaspberryPis to separate
     * @return the saved split cluster
     * @throws IllegalArgumentException if id or splitCluster is null
     */
    public Cluster splitCluster(Long id, Cluster splitCluster) {
        if (id == null || splitCluster == null) {
            throw new IllegalArgumentException("Id and Cluster cannot be null");
        }
        Cluster ret = saveCluster(splitCluster);
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);

        cluster.getRooms().removeAll(splitCluster.getRooms());
        cluster.getRaspberryPis().removeAll(splitCluster.getRaspberryPis());
        saveCluster(cluster);
        return ret;
    }

    /**
     * Enables ecoMode on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void activateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setEcoModeEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Disables ecoMode on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void deactivateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setEcoModeEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Enables timed playback on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void activateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setTimedPlaybackEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Disables timed playback on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void deactivateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setTimedPlaybackEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Enables night mode on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void activateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setNightModeEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Disables night mode on all rooms of the specified cluster.
     *
     * @param id cluster ID
     */
    public void deactivateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setNightModeEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    /**
     * Sets night mode start and end times on all rooms of the specified cluster.
     *
     * @param id cluster ID
     * @param start night mode start time
     * @param end night mode end time
     */
    public void configureNightMode(Long id, LocalTime start, LocalTime end) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setStartTime(start);
                    room.setEndTime(end);
                    roomRepository.save(room);
                });
        saveCluster(cluster);
    }

    /**
     * Sets timed playback start time on all rooms of the specified cluster.
     *
     * @param id cluster ID
     * @param start timed playback start time
     */
    public void configureTimedPlayback(Long id, LocalTime start) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setTimedPlaybackStart(start);
                    roomRepository.save(room);
                });
        saveCluster(cluster);
    }

    /**
     * Sets eco mode cooldown duration on all rooms of the specified cluster.
     *
     * @param id cluster ID
     * @param duration cooldown duration for eco mode
     */
    public void configureEcoMode(Long id, Duration duration) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
            cluster.getRooms()
                .forEach(room -> {
                    room.setEcoModeCooldown(duration);
                    roomRepository.save(room);
                });
        saveCluster(cluster);
    }

    /**
     * Returns the next song in the playlist after the given currentSongId.
     * If currentSongId is null or no next song exists, returns the song with the smallest ID.
     *
     * @param currentSongId ID of the current song, may be null
     * @param playlist playlist to get the next song from
     * @return next Song in playlist
     * @throws NoSuchElementException if playlist has no songs
     */
    private Song getNextSong(Long currentSongId, Playlist playlist){
        List<Song> songs = new ArrayList<>(playlist.getSongs().stream().filter(s -> s.getId() != null).toList());
        if(songs.isEmpty()){
            throw new NoSuchElementException("No song found in playlist with id: " + playlist.getId());
        }
        if(currentSongId == null){
            return songs.stream().min(Comparator.comparing(Song::getId)).get();
        }
        List<Song> possibleNextSongs = new ArrayList<>();
        songs.forEach(song -> {
            if(song.getId() > currentSongId){
                possibleNextSongs.add(song);
            }
        });
        if(possibleNextSongs.isEmpty()){
            return songs.stream().min(Comparator.comparing(Song::getId)).get();
        }
        return possibleNextSongs.stream().min(Comparator.comparing(Song::getId)).get();
    }

    /**
     * Adjusts cluster playback based on the provided playback action.
     * Actions include SKIP, STOP, START_DEFAULT, and START_ALTERNATIVE.
     *
     * @param clusterId ID of the cluster
     * @param action playback action to apply
     */
    public void adjustClusterTowardsPlayback(Long clusterId, PlaybackAction action) {
        Cluster cluster = commonService.loadCluster(clusterId);
        switch (action) {
            case SKIP -> {
                cluster.setIsPlaying(Boolean.TRUE);
                cluster.setCurrentSongId(getNextSong(cluster.getCurrentSongId(), commonService.loadPlaylist(cluster.getCurrentPlaylistId())).getId());
            }
            case STOP -> cluster.setIsPlaying(Boolean.FALSE);
            case START_DEFAULT -> {
                cluster.setIsPlaying(Boolean.TRUE);
                cluster.setCurrentPlaylistId(cluster.getPlaylist1().getId());
                cluster.setCurrentSongId(getNextSong(null, commonService.loadPlaylist(cluster.getPlaylist1().getId())).getId());
            }
            case START_ALTERNATIVE -> {
                cluster.setIsPlaying(Boolean.TRUE);
                cluster.setCurrentPlaylistId(cluster.getPlaylist2().getId());
                cluster.setCurrentSongId(getNextSong(null, commonService.loadPlaylist(cluster.getPlaylist2().getId())).getId());
            }
        }
        clusterRepository.save(cluster);
    }

    /**
     * Retrieves the current playback state for the given cluster.
     * Logs and throws an exception if unable to connect to Raspberry Pis.
     *
     * @param clusterId ID of the cluster
     * @return playback state DTO for frontend
     * @throws CouldNotConnectToRaspberryPiException if connection to devices fails
     */
    public PlaybackStateFrontendDTO getPlaybackState(Long clusterId) {
        Cluster cluster = commonService.loadCluster(clusterId);

        try{
            PlaybackStateFrontendDTO state =  webappUpdater.handlePlaybackStateRequest(cluster).get();
            String songName = null;
            String playlistName = null;
            if(state.currentSongId() != null){
                songName = commonService.loadSong(state.currentSongId()).getTitle();
            }
            if(state.currentPlaylistId() != null){
                playlistName = commonService.loadPlaylist(state.currentPlaylistId()).getTitle();
            }
            return new PlaybackStateFrontendDTO(
                state.clusterId(),
                state.isPlaying(),
                state.currentSongId(),
                state.currentPlaylistId(),
                songName,
                playlistName,
                state.failedRaspberryPies()
            );
        }
        catch (ExecutionException | InterruptedException e) {
            Throwable cause = e.getCause();
            exceptionLogger.logException("playbackRequest", String.format("%s, %s", clusterId, "getPlaybackState"), cause);
            throw new CouldNotConnectToRaspberryPiException("Could not connect to raspberryPies of cluster " + cluster.getName());
        }
    }
}
