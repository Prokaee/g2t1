package at.qe.skeleton.services;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RaspberryPiService {
    private final RaspberryPiRepository raspberryPiRepository;

    @Autowired
    public RaspberryPiService(RaspberryPiRepository raspberryPiRepository) {
        this.raspberryPiRepository = raspberryPiRepository;
    }

    public RaspberryPi findRaspberryPiByGeneratedId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        return raspberryPiRepository.findByGenerateId(id).orElseThrow(
                () -> new EntityNotFoundException("RaspberryPi with id " + id + " not found")
        );
    }
}
