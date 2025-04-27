package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RaspberryPiMapper implements DTOMapper<RaspberryPi, RaspberryPiDTO> {
    private final CommonService commonService;

    public RaspberryPiMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public RaspberryPiDTO mapTo(RaspberryPi entity) {
        if (entity == null) {
            return null;
        }
        return new RaspberryPiDTO(
                entity.getId(),
                entity.getGenerateId(),
                entity.getCluster() != null
                        ? entity.getCluster().getId()
                        : null,
                entity.getSensorStations() != null
                        ? entity.getSensorStations().stream().map(SensorStation::getId).collect(Collectors.toSet())
                        : Set.of()
        );
    }

    @Override
    public RaspberryPi mapFrom(RaspberryPiDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("RaspberryPiDTO cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("RaspberryPiDTO.id cannot be null");
        }
        Function<Long, RaspberryPi> raspberryPiLoader = commonService::loadRaspberryPi;
        RaspberryPi entity = (RaspberryPi) commonService.loadSafe(raspberryPiLoader, dto.id(), LoadType.STRICT, RaspberryPi.class);
        entity.setGenerateId(dto.generatedId());

        Function<Long, Cluster> clusterLoader = commonService::loadCluster;
        entity.setCluster((Cluster) commonService.loadSafe(clusterLoader, dto.cluster()));
        entity.getSensorStations().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        Function<Long, SensorStation> sensorLoader = commonService::loadSensorStation;
        entity.getSensorStations().addAll(
                dto.sensorStations().stream()
                        .map(s -> (SensorStation) commonService.loadSafe(sensorLoader, s))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
        return entity;
    }
}
