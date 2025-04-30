package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NetworkMapper implements DTOMapper<Network, NetworkDTO> {

    private final CommonService commonService;

    @Autowired
    public NetworkMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public NetworkDTO mapTo(Network entity) {
        if (entity == null) {
            return null;
        }
        return new NetworkDTO(
            entity.getId(),
                entity.getUsers().stream()
                        .map(Userx::getId)
                        .collect(Collectors.toSet()),
                entity.getName()
        );
    }

    @Override
    public Network mapFrom(NetworkDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Network cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("NetworkDTO.id cannot be null");
        }

        Function<Long, Network> networkLoader = commonService::loadNetwork;
        Network entity = (Network) commonService.loadSafe(networkLoader, dto.id(), LoadType.STRICT, Network.class);

        Function<Long, Userx> userLoader = commonService::loadUser;
        entity.getUsers().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        entity.getUsers().addAll(
                dto.users().stream()
                        .map(userId -> (Userx) commonService.loadSafe(userLoader, userId, LoadType.RELAXED, Userx.class))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
        entity.setName(dto.name());
        return entity;
    }
}
