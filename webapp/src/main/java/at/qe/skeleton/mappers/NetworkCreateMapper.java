package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NetworkCreateMapper implements DTOMapper<Network, NetworkCreateDTO> {

    private final CommonService commonService;

    @Autowired
    public NetworkCreateMapper(CommonService commonService) {
        this.commonService = commonService;
    }


    @Override
    public NetworkCreateDTO mapTo(Network entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Network mapFrom(NetworkCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("NetworkCreateDTO cannot be null.");
        }

        Network entity = new Network();

        Function<Long, Userx> userLoader = commonService::loadUser;
        entity.getUsers().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        entity.getUsers().addAll(
                dto.users().stream()
                        .map(userId -> (Userx) commonService.loadSafe(userLoader, userId))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
        entity.setName(dto.name());
        return entity;
    }
}
