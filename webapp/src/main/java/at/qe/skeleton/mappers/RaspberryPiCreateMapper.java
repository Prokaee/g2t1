package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between RaspberryPiCreateDTO and RaspberryPi.
 */
@Service
public class RaspberryPiCreateMapper implements DTOMapper<RaspberryPi, RaspberryPiCreateDTO> {
    private final CommonService commonService;

    public RaspberryPiCreateMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public RaspberryPiCreateDTO mapTo(RaspberryPi entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public RaspberryPi mapFrom(RaspberryPiCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("RaspberryPiCreateDTO cannot be null");
        }

        RaspberryPi entity = new RaspberryPi();
        Function<Long, Cluster> clusterLoader = commonService::loadCluster;
        entity.setCluster((Cluster) commonService.loadSafe(clusterLoader, dto.cluster(), LoadType.RELAXED, Cluster.class));
        return entity;
    }
}
