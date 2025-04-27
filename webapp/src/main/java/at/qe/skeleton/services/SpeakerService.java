package at.qe.skeleton.services;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SensorStationRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Set;

@Service
public class SpeakerService {
    private final SpeakerRepository speakerRepository;

    private final RoomRepository roomRepository;

    private final CommonService commonService;
    private final SensorStationRepository sensorStationRepository;

    @Autowired
    public SpeakerService(SpeakerRepository speakerRepository, RoomRepository roomRepository, CommonService commonService, SensorStationRepository sensorStationRepository) {
        this.speakerRepository = speakerRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
        this.sensorStationRepository = sensorStationRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    public Set<Speaker> findSpeakerByRoom(Room room) {
        return room.getSpeakers();
    }

    public Speaker saveSpeaker(Speaker speaker) {speakerRepository.delete(speaker);
        Speaker original;
        if(!speaker.isNew()) {
            original = commonService.loadSpeaker(speaker.getId(), AccessControlOperation.UPDATE);
            original.setRoom(speaker.getRoom());
            SensorStation originalSensorStation = original.getSensorStation();
            originalSensorStation.getSpeakers().remove(original);
            sensorStationRepository.save(originalSensorStation);
        }
        else {
            commonService.authorizeCreateOperation(speaker);
            original = speaker;
        }
        Room room = commonService.loadRoom(speaker.getRoom().getId());
        SensorStation sensorStation = commonService.loadSensorStation(speaker.getSensorStation().getId());
        sensorStation.getSpeakers().add(original);
        room.getSpeakers().add(original);
        speakerRepository.save(speaker);
        roomRepository.save(room);
        sensorStationRepository.save(sensorStation);
        return original;
    }

    private void deleteSpeaker(Long id) {
        Speaker speaker = commonService.loadSpeaker(id,AccessControlOperation.DELETE);
        Room room = commonService.loadRoom(speaker.getRoom().getId());
        room.getSpeakers().remove(speaker);
        roomRepository.save(room);
        speakerRepository.delete(speaker);
    }

    public void deleteSpeaker(Speaker speaker) {
        deleteSpeaker(speaker.getId());
    }
}
