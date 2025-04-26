package at.qe.skeleton.services;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SensorStationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;

    private final RoomRepository roomRepository;

    private final CommonService commonService;
    private final RaspberryPiRepository raspberryPiRepository;

    @Autowired
    public SensorStationService(SensorStationRepository sensorStationRepository, RoomRepository roomRepository, CommonService commonService, RaspberryPiRepository raspberryPiRepository) {
        this.sensorStationRepository = sensorStationRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
        this.raspberryPiRepository = raspberryPiRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<SensorStation> findAll() {
        return sensorStationRepository.findAll();
    }

    public SensorStation save(SensorStation sensorStation) {
        SensorStation original;
        Room newRoom = commonService.loadRoom(sensorStation.getRoom().getId());
        RaspberryPi newRaspberryPi = commonService.loadRaspberryPi(sensorStation.getRaspberryPi().getId());
        if(sensorStation.isNew()){
            original = sensorStation;
            commonService.authorizeCreateOperation(original);
        }
        else{
            original = commonService.loadSensorStation(sensorStation.getId(), AccessControlOperation.UPDATE);
            Room originalRoom = original.getRoom();
            RaspberryPi originalRaspberryPi = original.getRaspberryPi();

            originalRoom.getSensorStations().remove(original);
            originalRaspberryPi.getSensorStations().remove(original);
            sensorStationRepository.save(original);
            raspberryPiRepository.save(newRaspberryPi);

            original.setRoom(sensorStation.getRoom());
            original.setRaspberryPi(sensorStation.getRaspberryPi());
        }
        sensorStationRepository.save(original);

        newRoom.getSensorStations().add(original);
        newRaspberryPi.getSensorStations().add(original);
        roomRepository.save(newRoom);
        raspberryPiRepository.save(newRaspberryPi);
        return original;
    }

    private void deleteSensorStation(Long id){
        SensorStation sensorStation = commonService.loadSensorStation(id, AccessControlOperation.DELETE);
        RaspberryPi raspberryPi = sensorStation.getRaspberryPi();
        Room room = sensorStation.getRoom();
        room.getSensorStations().remove(sensorStation);
        raspberryPi.getSensorStations().remove(sensorStation);
        roomRepository.save(room);
        raspberryPiRepository.save(raspberryPi);
        sensorStationRepository.delete(sensorStation);
    }

    public void deleteSensorStation(SensorStation sensorStation){
        deleteSensorStation(sensorStation.getId());
    }
}
