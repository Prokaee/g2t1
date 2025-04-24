package at.qe.skeleton.services;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RaspberryPiService {
    private final RaspberryPiRepository raspberryPiRepository;
    private final Map<Long, String> raspberryPiToIpMap = new HashMap<>();

    @Autowired
    public RaspberryPiService(RaspberryPiRepository raspberryPiRepository) {
        this.raspberryPiRepository = raspberryPiRepository;
    }

    public RaspberryPi findRaspberryPiByGeneratedId(Long generatedId) {
        if (generatedId == null) {
            throw new IllegalArgumentException("Generated Id cannot be null");
        }
        return raspberryPiRepository.findByGenerateId(generatedId).orElseThrow(
                () -> new EntityNotFoundException("RaspberryPi with generated id " + generatedId + " not found")
        );
    }

    public RaspberryPi saveRaspberryPi(RaspberryPi raspberryPi) {
        if (raspberryPi == null) {
            throw new IllegalArgumentException("RaspberryPi cannot be null");
        }
        if (raspberryPi.isNew()) {
            raspberryPi.setGenerateId(null);
        }
        raspberryPi.getCluster().getRaspberryPis().add(raspberryPi);
        raspberryPi.getSensorStations().forEach(station -> station.setRaspberryPi(raspberryPi));
        return raspberryPiRepository.save(raspberryPi);
    }

    public RaspberryPi registerRaspberryPi(Long generatedId, String ip) {
        if (generatedId == null) {
            throw new IllegalArgumentException("Generated Id cannot be null");
        }
        RaspberryPi raspberryPi = findRaspberryPiByGeneratedId(generatedId);
        raspberryPi.setIpAddress(ip);
        raspberryPiToIpMap.put(generatedId, ip);
        return saveRaspberryPi(raspberryPi);
    }


}
