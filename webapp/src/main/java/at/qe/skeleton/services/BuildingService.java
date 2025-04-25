package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;


@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;

    private final CommonService commonService;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository, UserxRepository userxRepository, CommonService commonService) {
        this.buildingRepository = buildingRepository;
        this.commonService = commonService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Building> findAll() {
        return buildingRepository.findAll();
    }

    public Building save(Building building) {
        Building original;
        if(!building.isNew()){
            original = commonService.loadBuilding(building.getId(), AccessControlOperation.UPDATE);
            original.setName(building.getName());
            original.setRooms(building.getRooms());
        }
        else {
            commonService.authorizeCreateOperation(building);
            original = building;
        }
        building.getRooms().forEach(room -> {
            Building oldRoomBuilding = room.getBuilding();
            oldRoomBuilding.getRooms().remove(room);
            buildingRepository.save(oldRoomBuilding);
            room.setBuilding(original);
        });
        buildingRepository.save(original);
        return original;
    }

    private void deleteBuilding(Long id) {
        buildingRepository.delete(commonService.loadBuilding(id, AccessControlOperation.DELETE));
    }

    public void deleteBuilding(Building building) {
        deleteBuilding(building.getId());
    }
}
