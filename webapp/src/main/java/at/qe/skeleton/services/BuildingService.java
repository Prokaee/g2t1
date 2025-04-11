package at.qe.skeleton.services;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;

    private final RoomRepository roomRepository;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<Building> getAllBuildings() {
        return buildingRepository.findAll();
    }

}
