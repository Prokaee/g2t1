package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.model.Building;
import org.springframework.stereotype.Service;

/**
 * Mapping between BuildingCreateDTO and Building.
 */
@Service
public class BuildingCreateMapper implements DTOMapper<Building, BuildingCreateDTO> {
    @Override
    public BuildingCreateDTO mapTo(Building entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Building mapFrom(BuildingCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("BuildingCreateDTO cannot be null.");
        }

        Building entity = new Building();
        entity.setName(dto.name());
        return entity;
    }
}
