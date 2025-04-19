package at.qe.skeleton.services;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommonService {
    private final UserxRepository userRepository;

    private final BuildingRepository buildingRepository;

    private final RoomRepository roomRepository;

    private final SpeakerRepository speakerRepository;

    private final RaspberryPiRepository raspberryPiRepository;

    private final SensorStationRepository sensorStationRepository;

    private final ClusterRepository clusterRepository;

    private final NetworkRepository networkRepository;

    private final PlaylistRepository playlistRepository;

    private final SongRepository songRepository;

    @Autowired
    public CommonService(UserxRepository userRepository, BuildingRepository buildingRepository, RoomRepository roomRepository, SpeakerRepository speakerRepository, RaspberryPiRepository raspberryPiRepository, SensorStationRepository sensorStationRepository, ClusterRepository clusterRepository, NetworkRepository networkRepository, PlaylistRepository playlistRepository, SongRepository songRepository) {
        this.userRepository = userRepository;
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.speakerRepository = speakerRepository;
        this.raspberryPiRepository = raspberryPiRepository;
        this.sensorStationRepository = sensorStationRepository;
        this.clusterRepository = clusterRepository;
        this.networkRepository = networkRepository;
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
    }

    /**
     * Returns the currently authenticated user.
     *
     * @return the authenticated user or null
     */
    public Userx getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findFirstByUsername(auth.getName()).orElse(null);
    }



    private <T> T loadEntity(AbstractRepository<T, Long> repository, Long id, Boolean manage){
        if(id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        T entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format("Entity of type %s with id %s was not found", repository.getClass().getName(), id)));
        if(entity instanceof AccessControl){
            if(manage){
                ((AccessControl) entity).manageAccessControl(getAuthenticatedUser());
            }
            else {
                ((AccessControl) entity).loadAccessControl(getAuthenticatedUser());
            }
        }
        return entity;
    }

    private <T> T loadEntity(AbstractRepository<T, Long> repository, Long id){
        if(id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        T entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format("Entity of type %s with id %s was not found", repository.getClass().getName(), id)));
        if(entity instanceof AccessControl){
            ((AccessControl) entity).loadAccessControl(getAuthenticatedUser());
        }
        return entity;
    }

    /**
     * Load functions:
     */

    public Room loadRoom(Long id) {
        return loadEntity(roomRepository, id);
    }

    public Room loadRoom(Long id, Boolean manage) {
        return loadEntity(roomRepository, id, manage);
    }

    public Cluster loadCluster(Long id) {
        return loadEntity(clusterRepository, id);
    }

    public Cluster loadCluster(Long id, Boolean manage) { return loadEntity(clusterRepository, id, manage); }

    public Network loadNetwork(Long id) {
        return loadEntity(networkRepository, id);
    }

    public Network loadNetwork(Long id, Boolean manage) {return loadEntity(networkRepository, id, manage); }

    public Speaker loadSpeaker(Long id) {
        return loadEntity(speakerRepository, id);
    }

    public Speaker loadSpeaker(Long id, Boolean manage) {return loadEntity(speakerRepository, id, manage); }

    public RaspberryPi loadRaspberryPi(Long id) {
        return loadEntity(raspberryPiRepository, id);
    }

    public RaspberryPi loadRaspberryPi(Long id, Boolean manage) { return loadEntity(raspberryPiRepository, id, manage); }

    public SensorStation loadSensorStation(Long id) {
        return loadEntity(sensorStationRepository, id);
    }

    public SensorStation loadSensorStation(Long id, Boolean manage) { return loadEntity(sensorStationRepository, id, manage); }

    public Building loadBuilding(Long id) {
        return loadEntity(buildingRepository, id);
    }

    public Building loadBuilding(Long id, Boolean manage) { return loadEntity(buildingRepository, id, manage); }

    public Song loadSong(Long id) {
        return loadEntity(songRepository, id);
    }

    public Song loadSong(Long id, Boolean manage) {return loadEntity(songRepository, id, manage); }

    public Userx loadUser(Long id) {
        return loadEntity(userRepository, id);
    }

    public Userx loadUser(Long id, Boolean manage) {return loadEntity(userRepository, id, manage); }

    public Playlist loadPlaylist(Long id) {
        return loadEntity(playlistRepository, id);
    }

    public Playlist loadPlaylist(Long id, Boolean manage) {return loadEntity(playlistRepository, id, manage); }

}
