package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomCreateMapper implements DTOMapper<Room, RoomCreateDTO> {

    private final CommonService commonService;

    @Autowired
    public RoomCreateMapper(CommonService commonService) {
        this.commonService = commonService;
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
        room.setBuilding(commonService.loadBuilding(dto.building()));
        room.setCluster(commonService.loadCluster(dto.cluster()));
        return room;
    }
}
