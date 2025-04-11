package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
<<<<<<< HEAD
import at.qe.skeleton.model.Room;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.proxy.EntityNotFoundDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.Optional;

@Service
public class BuildingService {
=======
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class BuildingService {

>>>>>>> 91284a77 (changed roles private route not visible)
    private final BuildingRepository buildingRepository;

    private final RoomRepository roomRepository;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
    }

<<<<<<< HEAD
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Building> findAll() {
        Collection<Building> buildings = buildingRepository.findAll();
        if(buildings.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No buildings found");
        }
        return buildings;
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN' , 'NET_ADMIN' , 'NET_USER')")
    public Building loadBuilding(Long id) {
        return buildingRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Building with id %s not found", id)));
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building save(Building building) {
        Building original = building;
        if(!building.isNew()){
            original = loadBuilding(building.getId());
            original.setName(building.getName());
        }
        try{
            buildingRepository.save(building);
        }
        catch (DataIntegrityViolationException d){
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("A Building with the name %s already exists", building.getName()));
        }
        return building;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteBuilding(Long id) {
        buildingRepository.delete(loadBuilding(id));
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<Building> getAllBuildings() {
        return buildingRepository.findAll();
>>>>>>> 91284a77 (changed roles private route not visible)
    }

}
