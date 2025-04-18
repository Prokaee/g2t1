package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomCreateMapper implements DTOMapper<Room, RoomCreateDTO> {

    private final RoomService roomService;
    private final BuildingService buildingService;
    private final ClusterService clusterService;

    @Autowired
    public RoomCreateMapper(RoomService roomService, BuildingService buildingService, ClusterService clusterService) {
        this.roomService = roomService;
        this.buildingService = buildingService;
        this.clusterService = clusterService;
    }

    @Override
    public RoomCreateDTO mapTo(Room entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Room mapFrom(RoomCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Room room = new Room();
        room.setName(dto.name());
        room.setBuilding(buildingService.loadBuilding(dto.building()));
        room.setCluster(clusterService.loadCluster(dto.cluster()));
        return room;
    }
}
