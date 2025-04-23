package at.qe.skeleton.services;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.RaspberryPiRepository;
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
        if(sensorStation.isNew()){
            original = sensorStation;
            commonService.authorizeCreateOperation(original);
        }
        else{
            original = commonService.loadSensorStation(sensorStation.getId(), AccessControlOperation.UPDATE);
            System.out.println("sensorStation: " + sensorStation);

            RaspberryPi oldRaspberryPi = original.getRaspberryPi();
            System.out.println("raspberrypi: " + original.getRaspberryPi().getSensorStations());


            oldRaspberryPi.getSensorStations().remove(original);
            raspberryPiRepository.save(oldRaspberryPi);
            System.out.println("Raspberry Pi: " + oldRaspberryPi);
            System.out.println(oldRaspberryPi.getSensorStations());
            original.setRoom(sensorStation.getRoom());
            original.setRaspberryPi(sensorStation.getRaspberryPi());
        }
        Room room = commonService.loadRoom(original.getRoom().getId());
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(original.getRaspberryPi().getId());
        sensorStationRepository.save(original);
        room.getSensorStations().add(original);
        raspberryPi.getSensorStations().add(original);
        roomRepository.save(room);
        raspberryPiRepository.save(raspberryPi);
        return original;
    }

    private void deleteSensorStation(Long id){
        sensorStationRepository.delete(commonService.loadSensorStation(id, AccessControlOperation.DELETE));
    }

    public void deleteSensorStation(SensorStation sensorStation){
        deleteSensorStation(sensorStation.getId());
    }
}
