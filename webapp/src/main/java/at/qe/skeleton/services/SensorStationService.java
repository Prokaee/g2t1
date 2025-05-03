package at.qe.skeleton.services;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SensorStationRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Service
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;

    private final RoomRepository roomRepository;

    private final CommonService commonService;

    private final RaspberryPiRepository raspberryPiRepository;

    private final SpeakerRepository speakerRepository;

    @Autowired
    public SensorStationService(SensorStationRepository sensorStationRepository, RoomRepository roomRepository, CommonService commonService, RaspberryPiRepository raspberryPiRepository, SpeakerRepository speakerRepository) {
        this.sensorStationRepository = sensorStationRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
        this.raspberryPiRepository = raspberryPiRepository;
        this.speakerRepository = speakerRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<SensorStation> findAll() {
        return sensorStationRepository.findAll();
    }

    public Set<SensorStation> findSensorStationsByRoom(Room room) {
        return room.getSensorStations();
    }

    public Set<SensorStation> findSensorStationByRaspberryPi(RaspberryPi raspberryPi) {
        return raspberryPi.getSensorStations();
    }

    public Set<SensorStation> getAllVisibleSensorStations() {
        Set<SensorStation> visibleSensorStations = new HashSet<>();
        Set<SensorStation> allSensorStations = new HashSet<>(sensorStationRepository.findAll());
        allSensorStations.forEach(raspberryPi -> {
            try{
                commonService.loadSensorStation(raspberryPi.getId());
                visibleSensorStations.add(raspberryPi);
            }
            catch (SecurityException ignored){}
        });
        return visibleSensorStations;
    }

    public SensorStation saveSensorStation(SensorStation sensorStation) {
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
            original.setSpeakers(sensorStation.getSpeakers());
        }
        sensorStationRepository.save(original);
        Collection<Speaker> speakers = original.getSpeakers();
        speakers.forEach(speaker -> {
            speaker.setSensorStation(original);
            speakerRepository.save(speaker);
        });
        newRoom.getSensorStations().add(original);
        newRaspberryPi.getSensorStations().add(original);
        roomRepository.save(newRoom);
        raspberryPiRepository.save(newRaspberryPi);
        return original;
    }

    private void deleteSensorStation(Long id){
        SensorStation sensorStation = commonService.loadSensorStation(id, AccessControlOperation.DELETE);

        RaspberryPi raspberryPi = sensorStation.getRaspberryPi();
        if (raspberryPi != null) {
            raspberryPi.getSensorStations().remove(sensorStation);
            raspberryPiRepository.save(raspberryPi);
        }

        Room room = sensorStation.getRoom();
        if (room != null) {
            sensorStation.setRoom(null);
            room.getSensorStations().remove(sensorStation);
            roomRepository.save(room);
        }

        Set<Speaker> speakers = speakerRepository.findAllBySensorStation(sensorStation);
        speakers.forEach(speaker -> speaker.setSensorStation(null));
        sensorStationRepository.delete(sensorStation);
    }

    public void deleteSensorStation(SensorStation sensorStation){
        if (sensorStation == null) {
            throw new IllegalArgumentException("sensorStation cannot be null");
        }
        deleteSensorStation(sensorStation.getId());
    }
}
