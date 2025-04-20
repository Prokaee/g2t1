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

    private final CommonService commonService;

    @Autowired
    public SpeakerService(SpeakerRepository speakerRepository, RoomRepository roomRepository, CommonService commonService) {
        this.speakerRepository = speakerRepository;
        this.roomRepository = roomRepository;
        this.commonService = commonService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    public void saveSpeaker(Speaker speaker) {speakerRepository.delete(speaker);
        Speaker original = speaker;
        if(!speaker.isNew()) {
            original = commonService.loadSpeaker(speaker.getId(), AccessControlOperation.UPDATE);
            original.setRoom(speaker.getRoom());
        }
        else {
            commonService.authorizeCreateOperation(speaker);
        }
        speaker.getRoom().getSpeakers().add(original);
        speakerRepository.save(speaker);
        roomRepository.save(speaker.getRoom());
    }

    private void deleteSpeaker(Long id) {
        Speaker speaker = commonService.loadSpeaker(id,AccessControlOperation.DELETE);
        speaker.getRoom().getSpeakers().remove(speaker);
        roomRepository.save(speaker.getRoom());
        speakerRepository.delete(speaker);
    }

    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    public void deleteSpeaker(Speaker speaker) {
        deleteSpeaker(speaker.getId());
    }

}
