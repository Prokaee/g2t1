package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class BuildingMapper implements DTOMapper<Building, BuildingDTO> {
    private final BuildingService buildingService;
    private final RoomService roomService;

    @Autowired
    public BuildingMapper(BuildingService buildingService, RoomService roomService) {
        this.buildingService = buildingService;
        this.roomService = roomService;
    }


    @Override
    public BuildingDTO mapTo(Building entity) {
        if (entity == null) {
            return null;
        }
        return new BuildingDTO(
                entity.getId(),
                entity.getName(),
                entity.getRooms().stream().map(Room::getId).collect(Collectors.toSet())
        );
    }

    @Override
    public Building mapFrom(BuildingDTO dto) {
        if (dto == null) {
            return null;
        }

        Building entity = new Building();
        if (dto.id() != null) {
            entity = buildingService.loadBuilding(dto.id());
        }
        entity.setName(dto.name());
        entity.setRooms(dto.rooms().stream().map(roomService::loadRoom).collect(Collectors.toSet()));
        return entity;
    }
}
