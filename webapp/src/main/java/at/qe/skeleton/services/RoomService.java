package at.qe.skeleton.services;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

@Service
public class RoomService extends CommonService{

    private final RoomRepository roomRepository;

    private final SpeakerRepository speakerRepository;

    private final BuildingRepository buildingRepository;

    private final ClusterRepository clusterRepository;

    @Autowired
    public RoomService(UserxRepository userRepository, BuildingRepository buildingRepository, RoomRepository roomRepository, SpeakerRepository speakerRepository, RaspberryPiRepository raspberryPiRepository, SensorStationRepository sensorStationRepository, ClusterRepository clusterRepository, NetworkRepository networkRepository, PlaylistRepository playlistRepository, SongRepository songRepository) {
        super(userRepository, buildingRepository, roomRepository, speakerRepository, raspberryPiRepository, sensorStationRepository, clusterRepository, networkRepository, playlistRepository, songRepository);
        this.roomRepository = roomRepository;
        this.speakerRepository = speakerRepository;
        this.buildingRepository = buildingRepository;
        this.clusterRepository = clusterRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Room> findAll() {
        Collection<Room> rooms = roomRepository.findAll();
        if(rooms.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No rooms found");
        }
        return rooms;
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public Room save(Room room) {
        Room original = room;
        if(!room.isNew()) {
            original = loadRoom(room.getId());
            original.setName(room.getName());
            original.setNightModeEnabled(room.getNightModeEnabled());
            original.setStartTime(room.getStartTime());
            original.setEndTime(room.getEndTime());
            original.setBuilding(room.getBuilding());
            original.setCluster(room.getCluster());
        }
        original.getCluster().getRooms().add(original);
        original.getBuilding().getRooms().add(original);

        try{
            roomRepository.save(original);
        }
        catch (ConstraintViolationException c){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room violates some constraints: " + c.getConstraintViolations().toString());
        }

        buildingRepository.save(original.getBuilding());
        clusterRepository.save(original.getCluster());
        return original;
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    private void deleteRoom(Long id){
        Room room = loadRoom(id);
        room.getBuilding().getRooms().remove(room);
        room.getCluster().getRooms().remove(room);
        buildingRepository.save(room.getBuilding());
        clusterRepository.save(room.getCluster());
        roomRepository.delete(room);
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public void deleteRoom(Room room){
        deleteRoom(room.getId());
    }
}


