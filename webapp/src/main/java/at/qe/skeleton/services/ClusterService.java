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

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Cluster> getAllClusters() {
        return Set.copyOf(clusterRepository.findAll());
    }

    public Set<Cluster> getAllClustersByNetwork(Long networkId) {
        if (networkId == null) {
            return Set.of();
        }
        return Set.copyOf(clusterRepository.findAllByNetwork_Id(networkId));
    }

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

    private void deleteCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Cluster id cannot be null");
        }
        //load cluster to verify action
        commonService.loadCluster(id, AccessControlOperation.DELETE);
        clusterRepository.deleteById(id);
    }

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

    public void activateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setEcoModeEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    public void deactivateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setEcoModeEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    public void activateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setTimedPlaybackEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    public void deactivateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setTimedPlaybackEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    public void activateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setNightModeEnabled(true);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

    public void deactivateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> {
            r.setNightModeEnabled(false);
            roomRepository.save(r);
        });
        saveCluster(cluster);
    }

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

    public void configureTimedPlayback(Long id, LocalTime start) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setTimedPlaybackStart(start);
                    roomRepository.save(room);
                });
        saveCluster(cluster);
    }

    public void configureEcoMode(Long id, Duration duration) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
            cluster.getRooms()
                .forEach(room -> {
                    room.setEcoModeCooldown(duration);
                    roomRepository.save(room);
                });
        saveCluster(cluster);
    }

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
