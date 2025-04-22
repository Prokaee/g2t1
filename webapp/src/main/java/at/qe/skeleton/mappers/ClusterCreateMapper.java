package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.*;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ClusterCreateMapper implements DTOMapper<Cluster, ClusterCreateDTO> {
    private final CommonService commonService;

    public ClusterCreateMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public ClusterCreateDTO mapTo(Cluster entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Cluster mapFrom(ClusterCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Cluster entity = new Cluster();
        entity.setTimedPlaybackStart(dto.timedPlaybackStart());
        entity.setPlaylist1(commonService.loadPlaylist(dto.playlist1()));
        entity.setPlaylist2(commonService.loadPlaylist(dto.playlist2()));
        entity.setNetwork(commonService.loadNetwork(dto.network()));

        entity.getRaspberryPis().clear();
        entity.getRaspberryPis().addAll(
                dto.raspberryPis().stream()
                        .map(commonService::loadRaspberryPi)
                        .collect(Collectors.toSet())
        );

        entity.getRooms().clear();
        entity.getRooms().addAll(
                dto.rooms().stream()
                        .map(commonService::loadRoom)
                        .collect(Collectors.toSet())
        );
        entity.setName(dto.name());
        return entity;
    }
}
