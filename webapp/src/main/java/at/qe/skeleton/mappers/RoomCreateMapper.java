package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between RoomCreateDTO and Room.
 */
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
            throw new IllegalArgumentException("RoomCreateDTO cannot be null");
        }
        Room room = new Room();
        room.setName(dto.name());

        Function<Long, Building> buildingLoader = commonService::loadBuilding;
        room.setBuilding((Building) commonService.loadSafe(buildingLoader, dto.building(), LoadType.STRICT, Building.class));

        Function<Long, Cluster> clusterLoader = commonService::loadCluster;
        room.setCluster((Cluster) commonService.loadSafe(clusterLoader, dto.cluster()));
        return room;
    }
}
