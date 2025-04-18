package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.stereotype.Service;

@Service
public class RaspberryPiCreateMapper implements DTOMapper<RaspberryPi, RaspberryPiCreateDTO> {
    private final ClusterService clusterService;
    private final SensorStationService sensorStationService;

    public RaspberryPiCreateMapper(ClusterService clusterService, SensorStationService sensorStationService) {
        this.clusterService = clusterService;
        this.sensorStationService = sensorStationService;
    }

    @Override
    public RaspberryPiCreateDTO mapTo(RaspberryPi entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public RaspberryPi mapFrom(RaspberryPiCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        RaspberryPi entity = new RaspberryPi();
        entity.setCluster(clusterService.loadCluster(dto.cluster()));
        return entity;
    }
}
