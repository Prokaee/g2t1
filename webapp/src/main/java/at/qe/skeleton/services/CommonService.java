package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.UnknownException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Persistable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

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
        Optional<Userx> authenticatedUser = userRepository.findFirstByUsername(auth.getName());
        if(authenticatedUser.isEmpty()){
            Long generatedId = Long.parseLong(auth.getName());
            Optional<RaspberryPi> raspberryPi = raspberryPiRepository.findByGenerateId(generatedId);
            if(raspberryPi.isPresent()){
                Userx artificialUser = new Userx();
                artificialUser.setUsername("Raspberry pi with generated id " + generatedId);
                artificialUser.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
                return artificialUser;
            }
            return null;
        }
        return authenticatedUser.get();
    }



    private <T> T loadEntity(AbstractRepository<T, Long> repository, Long id, AccessControlOperation operation){
        if(id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        T entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format("Entity of type %s with id %s was not found", repository.getClass().getName(), id)));
        try{
            if(entity instanceof AccessControl accessControlEntity){
                switch (operation) {
                    case UPDATE:
                        accessControlEntity.manageAccessControl(getAuthenticatedUser());
                        break;
                    case LOAD:
                        accessControlEntity.loadAccessControl(getAuthenticatedUser());
                        break;
                    case DELETE:
                        accessControlEntity.authorizeDeleteOperation(getAuthenticatedUser());
                        break;
                    case LOAD_VIA_RASPBERRY:
                        break;
                }
            }
        }
        catch (NullPointerException e){
            throw new SecurityException(String.format("User %s is not authorized to load this entity", getAuthenticatedUser().getUsername()));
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

    public void authorizeCreateOperation(AccessControl entity) {
        entity.authorizeCreateOperation(getAuthenticatedUser());
    }

    /**
     * Load functions:
     */

    public Room loadRoom(Long id) {
        return loadEntity(roomRepository, id);
    }

    public Room loadRoom(Long id, AccessControlOperation operation) {
        return loadEntity(roomRepository, id, operation);
    }

    public Cluster loadCluster(Long id) {
        return loadEntity(clusterRepository, id, AccessControlOperation.LOAD);
    }

    public Cluster loadCluster(Long id, AccessControlOperation operation) { return loadEntity(clusterRepository, id, operation); }

    public Network loadNetwork(Long id) {
        return loadEntity(networkRepository, id ,AccessControlOperation.LOAD);
    }

    public Network loadNetwork(Long id, AccessControlOperation operation) {return loadEntity(networkRepository, id, operation); }

    public Speaker loadSpeaker(Long id) {
        return loadEntity(speakerRepository, id,AccessControlOperation.LOAD);
    }

    public Speaker loadSpeaker(Long id, AccessControlOperation operation) {return loadEntity(speakerRepository, id, operation); }

    public RaspberryPi loadRaspberryPi(Long id) {
        return loadEntity(raspberryPiRepository, id ,AccessControlOperation.LOAD);
    }

    public RaspberryPi loadRaspberryPi(Long id, AccessControlOperation operation) { return loadEntity(raspberryPiRepository, id, operation); }

    public SensorStation loadSensorStation(Long id) {
        return loadEntity(sensorStationRepository, id,AccessControlOperation.LOAD);
    }

    public SensorStation loadSensorStation(Long id, AccessControlOperation operation) { return loadEntity(sensorStationRepository, id, operation); }

    public Building loadBuilding(Long id) {
        return loadEntity(buildingRepository, id,AccessControlOperation.LOAD);
    }

    public Building loadBuilding(Long id, AccessControlOperation operation) { return loadEntity(buildingRepository, id, operation); }

    public Song loadSong(Long id) {
        return loadEntity(songRepository, id,AccessControlOperation.LOAD);
    }

    public Song loadSong(Long id, AccessControlOperation operation) {return loadEntity(songRepository, id, operation); }

    public Userx loadUser(Long id) {
        return loadEntity(userRepository, id,AccessControlOperation.LOAD);
    }

    public Userx loadUser(Long id, AccessControlOperation operation) {return loadEntity(userRepository, id, operation); }

    public Playlist loadPlaylist(Long id) {
        return loadEntity(playlistRepository, id,AccessControlOperation.LOAD);
    }

    public Playlist loadPlaylist(Long id, AccessControlOperation operation) {return loadEntity(playlistRepository, id, operation); }

    public <T extends Persistable<Long>> Persistable<Long> loadSafe(Function<Long, T> load, Long id) {
        try {
            return load.apply(id);
        } catch (Exception e) {
            return null;
        }
    }

    public <T extends Persistable<Long>> Persistable<Long> loadSafe(Function<Long, T> load, Long id, LoadType loadType, Class<T> clazz) {
        String classname = clazz.getSimpleName();
        try {
            return load.apply(id);
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                throw new IllegalArgumentException(String.format("%s Id cannot be null.", classname));
            } else if (e instanceof EntityNotFoundException) {
                throw new EntityNotFoundException(String.format("%s with id %s was not found.", classname, id));
            }
            throw new UnknownException("Unable to load " + classname + " with id " + id);
        }
    }

    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public <T extends Persistable<Long>> Persistable<Long> loadFresh(Function<Long, T> load, Long id) {
        T object = load.apply(id);
        return object;
    }
}
