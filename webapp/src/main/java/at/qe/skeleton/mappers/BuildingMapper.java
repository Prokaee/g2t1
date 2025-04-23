package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class BuildingMapper implements DTOMapper<Building, BuildingDTO> {
    private final CommonService commonService;


    @Autowired
    public BuildingMapper(CommonService commonService) {
        this.commonService = commonService;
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
            entity = commonService.loadBuilding(dto.id());
        }
        entity.setName(dto.name());
        entity.getRooms().clear();
        entity.getRooms().addAll(
                dto.rooms().stream()
                        .map(commonService::loadRoom)
                        .collect(Collectors.toSet()));
        return entity;
    }
}
