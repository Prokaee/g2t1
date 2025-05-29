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

/**
 * Service for managing {@link Speaker} entities.
 * Provides methods for CRUD operations and access control checks.
 */
@Service
public class SpeakerService {
    private final SpeakerRepository speakerRepository;

    private final RoomRepository roomRepository;

    private final CommonService commonService;

    @Autowired
    public SpeakerService(SpeakerRepository speakerRepository, RoomRepository roomRepository, CommonService commonService) {
        this.speakerRepository = speakerRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
    }

    /**
     * Returns all speakers in the system.
     * Access is restricted to users with the 'SYSTEM_ADMIN' authority.
     *
     * @return a collection of all speakers
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    /**
     * Returns all speakers assigned to the specified room.
     *
     * @param room the room whose speakers are to be retrieved
     * @return a set of speakers in the given room
     */
    public Set<Speaker> findSpeakerByRoom(Room room) {
        return room.getSpeakers();
    }

    /**
     * Returns all speakers that are visible to the current user.
     * Uses access control checks to filter visibility.
     *
     * @return a set of speakers visible to the current user
     */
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

    /**
     * Saves a speaker entity to the database.
     * If the speaker already exists, updates its room and sensor station.
     * If it's a new speaker, checks access and assigns references.
     *
     * @param speaker the speaker to save
     * @return the saved speaker
     */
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

    /**
     * Deletes the speaker with the given ID from the system.
     * Also removes the speaker from its room.
     *
     * @param id the ID of the speaker to delete
     */
    private void deleteSpeaker(Long id) {
        Speaker speaker = commonService.loadSpeaker(id,AccessControlOperation.DELETE);
        Room room = commonService.loadRoom(speaker.getRoom().getId());
        room.getSpeakers().remove(speaker);
        roomRepository.save(room);
        speakerRepository.delete(speaker);
    }

    /**
     * Deletes the given speaker from the system.
     *
     * @param speaker the speaker to delete
     */
    public void deleteSpeaker(Speaker speaker) {
        deleteSpeaker(speaker.getId());
    }
}
