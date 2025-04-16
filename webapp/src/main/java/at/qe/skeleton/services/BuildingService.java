package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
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
    private final BuildingRepository buildingRepository;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Building> findAll() {
        return buildingRepository.findAll();
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN' , 'NET_ADMIN' , 'NET_USER')")
    public Building loadBuilding(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        return buildingRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Building with id " + id + " not found"));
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
    private void deleteBuilding(Long id) {
        buildingRepository.delete(loadBuilding(id));
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteBuilding(Building building) {
        buildingRepository.delete(loadBuilding(building.getId()));
    }
}
