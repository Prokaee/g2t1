package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class RaspberryPiMapper implements DTOMapper<RaspberryPi, RaspberryPiDTO> {
    private final RaspberryPiService raspberryPiService;
    private final SensorStationService sensorStationService;
    private final ClusterService clusterService;

    public RaspberryPiMapper(RaspberryPiService raspberryPiService, SensorStationService sensorStationService, ClusterService clusterService) {
        this.raspberryPiService = raspberryPiService;
        this.sensorStationService = sensorStationService;
        this.clusterService = clusterService;
    }

    @Override
    public RaspberryPiDTO mapTo(RaspberryPi entity) {
        if (entity == null) {
            return null;
        }
        return new RaspberryPiDTO(
                entity.getId(),
                entity.getCluster().getId(),
                entity.getSensorStations().stream().map(SensorStation::getId).collect(Collectors.toSet())
        );
    }

    @Override
    public RaspberryPi mapFrom(RaspberryPiDTO dto) {
        if (dto == null) {
            return null;
        }
        RaspberryPi entity = new RaspberryPi();
        if (dto.id() != null) {
            entity = raspberryPiService.loadRaspberryPi(dto.id());
        }
        entity.setCluster(clusterService.loadCluster(dto.cluster()));
        entity.setSensorStations(dto.sensorStations().stream().map(sensorStationService::loadSensorStation).collect(Collectors.toSet()));
        return entity;
    }
}
