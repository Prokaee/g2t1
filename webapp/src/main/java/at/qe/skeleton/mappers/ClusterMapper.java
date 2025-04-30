package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ClusterMapper implements DTOMapper<Cluster, ClusterDTO> {
    private final CommonService commonService;

    @Autowired
    public ClusterMapper(CommonService commonService) {
        this.commonService = commonService;
    }


    @Override
    public ClusterDTO mapTo(Cluster entity) {
        if (entity == null) {
            return null;
        }
        return new ClusterDTO(
                entity.getId(),
                entity.getPlaylist1() != null ? entity.getPlaylist1().getId() : null,
                entity.getPlaylist2() != null ? entity.getPlaylist2().getId() : null,
                entity.getNetwork() != null ? entity.getNetwork().getId() : null,
                entity.getRaspberryPis().stream()
                        .map(RaspberryPi::getId)
                        .collect(Collectors.toSet()),
                entity.getRooms().stream()
                        .map(Room::getId)
                        .collect(Collectors.toSet()),
                entity.getName()
        );
    }

    @Override
    public Cluster mapFrom(ClusterDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Cluster cannot be null.");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("ClusterDTO.id cannot be null.");
        }
        Function<Long, Cluster> clusterLoader = commonService::loadCluster;
        Cluster entity = (Cluster) commonService.loadSafe(clusterLoader, dto.id(), LoadType.STRICT, Cluster.class);

        Function<Long, RaspberryPi> raspberryPiLoader = commonService::loadRaspberryPi;
        entity.getRaspberryPis().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        entity.getRaspberryPis().addAll(
                dto.raspberryPis().stream()
                        .map(rp -> (RaspberryPi) commonService.loadSafe(raspberryPiLoader, rp))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()));

        Function<Long, Room> roomLoader = commonService::loadRoom;
        entity.getRooms().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        entity.getRooms().addAll(
                dto.rooms().stream()
                        .map(r -> (Room) commonService.loadSafe(roomLoader, r))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );

        Function<Long, Network> networkLoader = commonService::loadNetwork;
        entity.setNetwork((Network) commonService.loadSafe(networkLoader, dto.network(), LoadType.STRICT, Network.class));

        Function<Long, Playlist> playlistLoader = commonService::loadPlaylist;
        entity.setPlaylist1((Playlist) commonService.loadSafe(playlistLoader, dto.playlist1()));
        entity.setPlaylist2((Playlist) commonService.loadSafe(playlistLoader, dto.playlist2()));
        entity.setName(dto.name());
        return entity;
    }
}
