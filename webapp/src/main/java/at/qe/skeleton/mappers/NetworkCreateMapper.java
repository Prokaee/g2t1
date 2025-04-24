package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.UserxService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class NetworkCreateMapper implements DTOMapper<Network, NetworkCreateDTO> {

    private final CommonService commonService;
    private final ClusterService clusterService;
    private final UserxService userxService;

    @Autowired
    public NetworkCreateMapper(CommonService commonService, ClusterService clusterService, UserxService userxService) {
        this.commonService = commonService;
        this.clusterService = clusterService;
        this.userxService = userxService;
    }


    @Override
    public NetworkCreateDTO mapTo(Network entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Network mapFrom(NetworkCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Network entity = new Network();
        entity.getClusters().clear();
        entity.getClusters().addAll(
                dto.clusters().stream()
                        .map(commonService::loadCluster)
                        .collect(Collectors.toSet())
        );
        entity.getUsers().clear();
        entity.getUsers().addAll(
                dto.users().stream()
                        .map(userId -> userxService.loadUser(userId).orElseThrow(
                                () -> new EntityNotFoundException("User with id " + userId + "not found"))
                        )
                        .collect(Collectors.toSet())
        );
        entity.setName(dto.name());
        return entity;
    }
}
