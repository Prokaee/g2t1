package at.qe.skeleton.services;

import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.SensorStationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;

    @Autowired
    public SensorStationService(SensorStationRepository sensorStationRepository) {
        this.sensorStationRepository = sensorStationRepository;
    }

    public SensorStation loadSensorStation(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("sensorStation cannot be null");
        }
        return sensorStationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("SensorStation with id " + id + " not found"));
    }
}
