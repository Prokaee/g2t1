package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Function;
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
            throw new IllegalArgumentException("ClusterCreateDTO cannot be null.");
        }
        Cluster entity = new Cluster();

        Function<Long, Playlist> playlistLoader = commonService::loadPlaylist;
        entity.setPlaylist1((Playlist) commonService.loadSafe(playlistLoader, dto.playlist1()));
        entity.setPlaylist2((Playlist) commonService.loadSafe(playlistLoader, dto.playlist2()));

        Function<Long, Network> networkLoader = commonService::loadNetwork;
        entity.setNetwork((Network) commonService.loadSafe(networkLoader, dto.network()));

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
                        .collect(Collectors.toSet())
        );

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
        entity.setName(dto.name());
        return entity;
    }
}
