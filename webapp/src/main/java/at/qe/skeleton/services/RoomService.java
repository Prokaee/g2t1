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
public class RoomService{

    private final RoomRepository roomRepository;

    private final BuildingRepository buildingRepository;

    private final ClusterRepository clusterRepository;

    private final CommonService commonService;

    @Autowired
    public RoomService(RoomRepository roomRepository, BuildingRepository buildingRepository, ClusterRepository clusterRepository, CommonService commonService) {
        this.roomRepository = roomRepository;
        this.buildingRepository = buildingRepository;
        this.clusterRepository = clusterRepository;
        this.commonService = commonService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Room> findAll() {
        return roomRepository.findAll();
    }

    public Room save(Room room) {
        Room original = room;
        if(!room.isNew()) {
            original = commonService.loadRoom(room.getId(),AccessControlOperation.UPDATE);
            original.setName(room.getName());
            original.setNightModeEnabled(room.getNightModeEnabled());
            original.setStartTime(room.getStartTime());
            original.setEndTime(room.getEndTime());
            original.setBuilding(room.getBuilding());
            original.setCluster(room.getCluster());
        }
        else{
            commonService.authorizeCreateOperation(original);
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

    private void deleteRoom(Long id){
        Room room = commonService.loadRoom(id, AccessControlOperation.DELETE);
        room.getBuilding().getRooms().remove(room);
        room.getCluster().getRooms().remove(room);
        buildingRepository.save(room.getBuilding());
        clusterRepository.save(room.getCluster());
        roomRepository.delete(room);
    }

    public void deleteRoom(Room room){
        deleteRoom(room.getId());
    }
}


