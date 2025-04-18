package at.qe.skeleton.services;

import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.repositories.SpeakerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

@Service
public class SpeakerService {
    private final SpeakerRepository speakerRepository;

    private final RoomRepository roomRepository;

    @Autowired
    public SpeakerService(SpeakerRepository speakerRepository, RoomRepository roomRepository) {
        this.speakerRepository = speakerRepository;
        this.roomRepository = roomRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    public Speaker loadSpeaker(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Speaker id cannot be null");
        }
        return speakerRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Building with id " + id + " not found"));
    }

    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    public void saveSpeaker(Speaker speaker) {speakerRepository.delete(speaker);
        Speaker original = speaker;
        if(!speaker.isNew()) {
            original = loadSpeaker(speaker.getId());
            original.setRoom(speaker.getRoom());
        }
        speaker.getRoom().getSpeakers().add(original);
        speakerRepository.save(speaker);
        roomRepository.save(speaker.getRoom());
    }

    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    private void deleteSpeaker(Long id) {
        Speaker speaker = loadSpeaker(id);
        speaker.getRoom().getSpeakers().remove(speaker);
        roomRepository.save(speaker.getRoom());
        speakerRepository.delete(speaker);
    }

    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    public void deleteSpeaker(Speaker speaker) {
        deleteSpeaker(speaker.getId());
    }

}
