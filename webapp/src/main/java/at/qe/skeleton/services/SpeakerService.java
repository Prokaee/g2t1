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
import java.util.HashSet;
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

    public Set<Speaker> getAllVisibleSpeakers() {
        Set<Speaker> visibleSpeakers = new HashSet<>();
        Set<Speaker> allSpeakers = new HashSet<>(speakerRepository.findAll());
        allSpeakers.forEach(speaker -> {
            try{
                commonService.loadSpeaker(speaker.getId());
                visibleSpeakers.add(speaker);
            }
            catch (SecurityException ignored){}
        });
        return visibleSpeakers;
    }

    public Speaker saveSpeaker(Speaker speaker) {
        Speaker original;
        if(!speaker.isNew()) {
            original = commonService.loadSpeaker(speaker.getId(), AccessControlOperation.UPDATE);
            SensorStation originalSensorStation = original.getSensorStation();
            Room originalRoom = original.getRoom();
            originalRoom.getSpeakers().remove(original);
            roomRepository.save(originalRoom);
            originalSensorStation.getSpeakers().remove(original);
            sensorStationRepository.save(originalSensorStation);
            original.setRoom(speaker.getRoom());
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
