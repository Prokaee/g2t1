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
    private final RaspberryPiService raspberryPiService;
    private final RoomService roomService;
    private final PlaylistService playlistService;
    private final NetworkService networkService;

    public ClusterCreateMapper(RaspberryPiService raspberryPiService, RoomService roomService, PlaylistService playlistService, NetworkService networkService) {
        this.raspberryPiService = raspberryPiService;
        this.roomService = roomService;
        this.playlistService = playlistService;
        this.networkService = networkService;
    }

    @Override
    public ClusterCreateDTO mapTo(Cluster entity) {
        if (entity == null) {
            return null;
        }
        return new ClusterCreateDTO(
                entity.getTimedPlaybackStart(),
                entity.getPlaylist1().getId(),
                entity.getPlaylist2().getId(),
                entity.getNetwork().getId(),
                entity.getRaspberryPis().stream().map(RaspberryPi::getId).collect(Collectors.toSet()),
                entity.getRooms().stream().map(Room::getId).collect(Collectors.toSet()),
                entity.getName()
        );
    }

    @Override
    public Cluster mapFrom(ClusterCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Cluster entity = new Cluster();
        entity.setTimedPlaybackStart(dto.timedPlaybackStart());
        entity.setPlaylist1(playlistService.loadPlaylist(dto.playlist1()));
        entity.setPlaylist2(playlistService.loadPlaylist(dto.playlist2()));
        entity.setNetwork(networkService.loadNetwork(dto.network()));
        entity.setRaspberryPis(dto.raspberryPis().stream().map(raspberryPiService::loadRaspberryPi).collect(Collectors.toSet()));
        entity.setRooms(dto.rooms().stream().map(roomService::loadRoom).collect(Collectors.toSet()));
        entity.setName(dto.name());
        return entity;
    }
}
