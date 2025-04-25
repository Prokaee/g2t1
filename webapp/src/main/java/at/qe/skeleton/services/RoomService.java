package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.*;
import jakarta.transaction.Transactional;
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
        Room original;
        Cluster cluster = commonService.loadCluster(room.getCluster().getId());
        Building building = commonService.loadBuilding(room.getBuilding().getId());
        if(!room.isNew()) {
            original = commonService.loadRoom(room.getId(),AccessControlOperation.UPDATE);

            Cluster originalCluster = original.getCluster();
            originalCluster.getRooms().remove(original);
            clusterRepository.save(originalCluster);

            Building originalBuilding = original.getBuilding();
            originalBuilding.getRooms().remove(original);
            buildingRepository.save(originalBuilding);

            original.setName(room.getName());
            original.setNightModeEnabled(room.getNightModeEnabled());
            original.setStartTime(room.getStartTime());
            original.setEndTime(room.getEndTime());
            original.setBuilding(room.getBuilding());
            original.setCluster(room.getCluster());
            original.setSpeakers(room.getSpeakers());
            original.setSensorStations(room.getSensorStations());
        }
        else{
            original = room;
            commonService.authorizeCreateOperation(original);
        }

        cluster.getRooms().add(original);
        building.getRooms().add(original);

        roomRepository.save(original);
        clusterRepository.save(cluster);
        buildingRepository.save(building);

        return original;
    }

    private void deleteRoom(Long id){
        Room room = commonService.loadRoom(id, AccessControlOperation.DELETE);
        Cluster cluster = commonService.loadCluster(room.getCluster().getId());
        Building building = commonService.loadBuilding(room.getBuilding().getId());
        building.getRooms().remove(room);
        cluster.getRooms().remove(room);
        roomRepository.delete(room);
        clusterRepository.save(room.getCluster());
        buildingRepository.save(building);
    }

    public void deleteRoom(Room room){
        deleteRoom(room.getId());
    }
}


