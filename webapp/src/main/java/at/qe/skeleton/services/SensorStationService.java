package at.qe.skeleton.services;

import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.repositories.SensorStationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;

    private final CommonService commonService;

    @Autowired
    public SensorStationService(SensorStationRepository sensorStationRepository, CommonService commonService) {
        this.sensorStationRepository = sensorStationRepository;
        this.commonService = commonService;
    }
}
