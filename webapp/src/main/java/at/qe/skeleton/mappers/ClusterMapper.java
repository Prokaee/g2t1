package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ClusterMapper implements DTOMapper<Cluster, ClusterDTO> {
    private final ClusterService clusterService;
    private final RaspberryPiService raspberryPiService;
    private final RoomService roomService;

    @Autowired
    public ClusterMapper(ClusterService clusterService, RaspberryPiService raspberryPiService, RoomService roomService) {
        this.clusterService = clusterService;
        this.raspberryPiService = raspberryPiService;
        this.roomService = roomService;
    }


    @Override
    public ClusterDTO mapTo(Cluster entity) {
        if (entity == null) {
            return null;
        }
        return new ClusterDTO(
                entity.getId(),
                entity.getTimedPlaybackStart(),
                entity.getPlaylist1().getId(),
                entity.getPlaylist2().getId(),
                entity.getNetwork().getId(),
                entity.getRaspberryPis().stream()
                        .map(RaspberryPi::getId)
                        .collect(Collectors.toSet()),
                entity.getRooms().stream()
                        .map(Room::getId)
                        .collect(Collectors.toSet()),
                entity.getName(),
                entity.isEcoModeEnabled(),
                entity.isTimedPlaybackEnabled()
        );
    }

    @Override
    public Cluster mapFrom(ClusterDTO dto) {
        if (dto == null) {
            return null;
        }

        Cluster entity = new Cluster();
        if (dto.id() != null) {
            entity = clusterService.loadCluster(dto.id());
        }

        entity.setTimedPlaybackStart(dto.timedPlaybackStart());
        entity.setRaspberryPis(dto.raspberryPis().stream().map(raspberryPiService::loadRaspberryPi).collect(Collectors.toSet()));
        entity.setRooms(dto.rooms().stream().map(roomService::loadRoom).collect(Collectors.toSet()));
        entity.setName(dto.name());
        entity.setEcoModeEnabled(dto.ecoModeEnabled());
        entity.setTimedPlaybackEnabled(dto.timedPlaybackEnabled());
        return entity;
    }
}
