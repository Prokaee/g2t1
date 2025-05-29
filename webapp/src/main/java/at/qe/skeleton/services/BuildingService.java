package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Service for accessing and manipulating building data.
 */
@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;

    private final CommonService commonService;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository, UserxRepository userxRepository, CommonService commonService) {
        this.buildingRepository = buildingRepository;
        this.commonService = commonService;
    }

    /**
     * Returns a collection of all buildings.
     *
     * @return the building collection
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Building> findAll() {
        return buildingRepository.findAll();
    }

    /**
     * Returns all buildings visible to the currently authenticated user.
     * Visibility is determined by access checks using {@link CommonService#loadBuilding(Long)}.
     *
     * @return the set of visible buildings
     */
    public Set<Building> getAllVisibleBuildings() {
        Set<Building> visibleBuildings = new HashSet<>();
        Set<Building> allBuildings = new HashSet<>(buildingRepository.findAll());
        allBuildings.forEach(building -> {
            try{
                commonService.loadBuilding(building.getId());
                visibleBuildings.add(building);
            }
            catch (SecurityException ignored){}
        });
        return visibleBuildings;
    }

    /**
     * Saves a building. Updates an existing building, or creates a new one.
     * For new buildings, create authorization is checked.
     * Also ensures consistency of room-building relationships.
     *
     * @param building the building to save
     * @return the saved building
     */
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
        buildingRepository.save(original);
        Set<Room> updateRooms = new HashSet<>(original.getRooms());
        updateRooms.forEach(room -> {
            Building oldBuildingOfRoom = room.getBuilding();
            oldBuildingOfRoom.getRooms().remove(room);
            buildingRepository.save(oldBuildingOfRoom);
            room.setBuilding(original);
        });
        return original;
    }

    /**
     * Deletes a building by id.
     *
     * @param id the buildings id to delete
     */
    private void deleteBuilding(Long id) {
        buildingRepository.delete(commonService.loadBuilding(id, AccessControlOperation.DELETE));
    }

    /**
     * Deletes a building.
     *
     * @param building the building to delete
     */
    public void deleteBuilding(Building building) {
        deleteBuilding(building.getId());
    }
}
