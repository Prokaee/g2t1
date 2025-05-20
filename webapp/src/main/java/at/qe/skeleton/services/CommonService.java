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

/**
 * CommonService provides centralized access to various domain entities
 * while enforcing security and access control based on the currently
 * authenticated user. It abstracts common loading operations with
 * authorization checks for CRUD operations and supports safe loading
 * of entities with error handling.
 */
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
     * Returns the currently authenticated user based on the security context.
     * If the authenticated principal is not found in the user repository,
     * attempts to identify it as a Raspberry Pi device and returns an artificial user.
     *
     * @return the authenticated Userx or an artificial user for Raspberry Pi, or null if not found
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

    /**
     * Loads an entity of type T by id with an optional access control operation.
     * Throws exceptions if the id is null, entity not found, or access control fails.
     *
     * @param repository the repository to load the entity from
     * @param id the id of the entity
     * @param operation the access control operation to enforce
     * @param <T> the entity type
     * @return the loaded entity
     * @throws IllegalArgumentException if id is null
     * @throws EntityNotFoundException if the entity cannot be found
     * @throws SecurityException if access is denied
     */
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

    /**
     * Loads an entity of type T by id with default LOAD access control.
     *
     * @param repository the repository to load the entity from
     * @param id the id of the entity
     * @param <T> the entity type
     * @return the loaded entity
     * @throws IllegalArgumentException if id is null
     * @throws EntityNotFoundException if the entity cannot be found
     */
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
     * Authorizes the creation operation on an entity for the currently authenticated user.
     *
     * @param entity the entity to authorize creation for
     * @throws SecurityException if the user is not authorized to create
     */
    public void authorizeCreateOperation(AccessControl entity) {
        entity.authorizeCreateOperation(getAuthenticatedUser());
    }

    /**
     * Loads a Room entity by id with default LOAD access control.
     *
     * @param id the id of the Room
     * @return the Room entity
     */
    public Room loadRoom(Long id) {
        return loadEntity(roomRepository, id);
    }

    /**
     * Loads a Room entity by id with a specified access control operation.
     *
     * @param id the id of the Room
     * @param operation the access control operation to enforce
     * @return the Room entity
     */
    public Room loadRoom(Long id, AccessControlOperation operation) {
        return loadEntity(roomRepository, id, operation);
    }

    /**
     * Loads a Cluster entity by its id with default LOAD access control.
     *
     * @param id the id of the Cluster
     * @return the loaded Cluster entity
     */
    public Cluster loadCluster(Long id) {
        return loadEntity(clusterRepository, id, AccessControlOperation.LOAD);
    }

    /**
     * Loads a Cluster entity by its id with a specified access control operation.
     *
     * @param id the id of the Cluster
     * @param operation the access control operation to enforce
     * @return the loaded Cluster entity
     */
    public Cluster loadCluster(Long id, AccessControlOperation operation) { return loadEntity(clusterRepository, id, operation); }

    /**
     * Loads a Network entity by its id with default LOAD access control.
     *
     * @param id the id of the Network
     * @return the loaded Network entity
     */
    public Network loadNetwork(Long id) {
        return loadEntity(networkRepository, id ,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Network entity by its id with a specified access control operation.
     *
     * @param id the id of the Network
     * @param operation the access control operation to enforce
     * @return the loaded Network entity
     */
    public Network loadNetwork(Long id, AccessControlOperation operation) {return loadEntity(networkRepository, id, operation); }

    /**
     * Loads a Speaker entity by its id with default LOAD access control.
     *
     * @param id the id of the Speaker
     * @return the loaded Speaker entity
     */
    public Speaker loadSpeaker(Long id) {
        return loadEntity(speakerRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Speaker entity by its id with a specified access control operation.
     *
     * @param id the id of the Speaker
     * @param operation the access control operation to enforce
     * @return the loaded Speaker entity
     */
    public Speaker loadSpeaker(Long id, AccessControlOperation operation) {return loadEntity(speakerRepository, id, operation); }

    /**
     * Loads a RaspberryPi entity by its id with default LOAD access control.
     *
     * @param id the id of the RaspberryPi
     * @return the loaded RaspberryPi entity
     */
    public RaspberryPi loadRaspberryPi(Long id) {
        return loadEntity(raspberryPiRepository, id ,AccessControlOperation.LOAD);
    }


    /**
     * Loads a RaspberryPi entity by its id with a specified access control operation.
     *
     * @param id the id of the RaspberryPi
     * @param operation the access control operation to enforce
     * @return the loaded RaspberryPi entity
     */
    public RaspberryPi loadRaspberryPi(Long id, AccessControlOperation operation) { return loadEntity(raspberryPiRepository, id, operation); }

    /**
     * Loads a SensorStation entity by its id with default LOAD access control.
     *
     * @param id the id of the SensorStation
     * @return the loaded SensorStation entity
     */
    public SensorStation loadSensorStation(Long id) {
        return loadEntity(sensorStationRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a SensorStation entity by its id with a specified access control operation.
     *
     * @param id the id of the SensorStation
     * @param operation the access control operation to enforce
     * @return the loaded SensorStation entity
     */
    public SensorStation loadSensorStation(Long id, AccessControlOperation operation) { return loadEntity(sensorStationRepository, id, operation); }

    /**
     * Loads a Building entity by its id with default LOAD access control.
     *
     * @param id the id of the Building
     * @return the loaded Building entity
     */
    public Building loadBuilding(Long id) {
        return loadEntity(buildingRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Building entity by its id with a specified access control operation.
     *
     * @param id the id of the Building
     * @param operation the access control operation to enforce
     * @return the loaded Building entity
     */
    public Building loadBuilding(Long id, AccessControlOperation operation) { return loadEntity(buildingRepository, id, operation); }


    /**
     * Loads a Song entity by its id with default LOAD access control.
     *
     * @param id the id of the Song
     * @return the loaded Song entity
     */
    public Song loadSong(Long id) {
        return loadEntity(songRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Song entity by its id with a specified access control operation.
     *
     * @param id the id of the Song
     * @param operation the access control operation to enforce
     * @return the loaded Song entity
     */
    public Song loadSong(Long id, AccessControlOperation operation) {return loadEntity(songRepository, id, operation); }

    /**
     * Loads a Userx entity by its id with default LOAD access control.
     *
     * @param id the id of the Userx
     * @return the loaded Userx entity
     */
    public Userx loadUser(Long id) {
        return loadEntity(userRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Userx entity by its id with a specified access control operation.
     *
     * @param id the id of the Userx
     * @param operation the access control operation to enforce
     * @return the loaded Userx entity
     */
    public Userx loadUser(Long id, AccessControlOperation operation) {return loadEntity(userRepository, id, operation); }

    /**
     * Loads a Playlist entity by its id with default LOAD access control.
     *
     * @param id the id of the Playlist
     * @return the loaded Playlist entity
     */
    public Playlist loadPlaylist(Long id) {
        return loadEntity(playlistRepository, id,AccessControlOperation.LOAD);
    }

    /**
     * Loads a Playlist entity by its id with a specified access control operation.
     *
     * @param id the id of the Playlist
     * @param operation the access control operation to enforce
     * @return the loaded Playlist entity
     */
    public Playlist loadPlaylist(Long id, AccessControlOperation operation) {return loadEntity(playlistRepository, id, operation); }

    /**
     * Safely loads an entity using the provided load function and id.
     * Returns null if any exception occurs during loading.
     *
     * @param load the function to load the entity
     * @param id the id of the entity
     * @param <T> the entity type
     * @return the loaded entity or null if loading failed
     */
    public <T extends Persistable<Long>> Persistable<Long> loadSafe(Function<Long, T> load, Long id) {
        try {
            return load.apply(id);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Safely loads an entity using the provided load function and id with detailed error handling.
     * Throws specific exceptions if the id is null or entity not found, or wraps others as UnknownException.
     *
     * @param load the function to load the entity
     * @param id the id of the entity
     * @param loadType the load type (unused in the method)
     * @param clazz the class of the entity
     * @param <T> the entity type
     * @return the loaded entity
     * @throws IllegalArgumentException if id is null
     * @throws EntityNotFoundException if entity not found
     * @throws UnknownException for other loading failures
     */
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

    /**
     * Loads an entity freshly in a new transaction using the provided load function and id.
     *
     * @param load the function to load the entity
     * @param id the id of the entity
     * @param <T> the entity type
     * @return the loaded entity
     */
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public <T extends Persistable<Long>> Persistable<Long> loadFresh(Function<Long, T> load, Long id) {
        T object = load.apply(id);
        return object;
    }
}
