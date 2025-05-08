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
        Speaker originalSpeaker;

        if (!speaker.isNew()) {
            originalSpeaker = commonService.loadSpeaker(speaker.getId(), AccessControlOperation.UPDATE);

            SensorStation oldStation = originalSpeaker.getSensorStation();
            if (oldStation != null) {
                oldStation.getSpeakers().remove(originalSpeaker);
            }

            SensorStation newStation = commonService.loadSensorStation(speaker.getSensorStation().getId());
            originalSpeaker.setSensorStation(newStation);
            newStation.getSpeakers().add(originalSpeaker);

            Room oldRoom = originalSpeaker.getRoom();
            if (oldRoom != null) {
                oldRoom.getSpeakers().remove(originalSpeaker);
            }

            Room newRoom = commonService.loadRoom(speaker.getRoom().getId());
            originalSpeaker.setRoom(newRoom);
            newRoom.getSpeakers().add(originalSpeaker);

            return speakerRepository.save(originalSpeaker);
        } else {
            commonService.authorizeCreateOperation(speaker);

            Room room = commonService.loadRoom(speaker.getRoom().getId());
            SensorStation station = commonService.loadSensorStation(speaker.getSensorStation().getId());

            speaker.setRoom(room);
            speaker.setSensorStation(station);
            room.getSpeakers().add(speaker);
            station.getSpeakers().add(speaker);

            return speakerRepository.save(speaker);
        }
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
