package at.qe.skeleton.services;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SensorStationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;

    private final RoomRepository roomRepository;

    private final CommonService commonService;

    @Autowired
    public SensorStationService(SensorStationRepository sensorStationRepository, RoomRepository roomRepository, CommonService commonService) {
        this.sensorStationRepository = sensorStationRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<SensorStation> findAll() {
        return sensorStationRepository.findAll();
    }

    public SensorStation save(SensorStation sensorStation) {
        SensorStation original;
        if(sensorStation.isNew()){
            original = sensorStation;
            commonService.authorizeCreateOperation(original);
        }
        else{
            original = commonService.loadSensorStation(sensorStation.getId(), AccessControlOperation.UPDATE);
            original.setRoom(sensorStation.getRoom());
        }
        Room room = commonService.loadRoom(original.getRoom().getId());
        room.getSensorStations().add(original);
        roomRepository.save(room);
        sensorStationRepository.save(original);
        return original;
    }

    private void deleteSensorStation(Long id){
        sensorStationRepository.delete(commonService.loadSensorStation(id, AccessControlOperation.DELETE));
    }

    public void deleteSensorStation(SensorStation sensorStation){
        deleteSensorStation(sensorStation.getId());
    }
}
