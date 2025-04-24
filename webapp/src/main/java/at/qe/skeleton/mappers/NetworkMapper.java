package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import at.qe.skeleton.services.UserxService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class NetworkMapper implements DTOMapper<Network, NetworkDTO> {

    private final NetworkService networkService;
    private final CommonService commonService;
    private final UserxService userxService;

    @Autowired
    public NetworkMapper(NetworkService networkService, CommonService commonService, UserxService userxService) {
        this.networkService = networkService;
        this.commonService = commonService;
        this.userxService = userxService;
    }

    @Override
    public NetworkDTO mapTo(Network entity) {
        if (entity == null) {
            return null;
        }
        return new NetworkDTO(
            entity.getId(),
                entity.getClusters().stream()
                        .map(Cluster::getId)
                        .collect(Collectors.toSet()),
                entity.getUsers().stream()
                        .map(Userx::getId)
                        .collect(Collectors.toSet()),
                entity.getName()
        );
    }

    @Override
    public Network mapFrom(NetworkDTO dto) {
        if (dto == null) {
            return null;
        }

        Network entity = new Network();
        if (dto.id() != null) {
            entity = commonService.loadNetwork(dto.id());
        }

        entity.getClusters().clear();  // This clears the existing clusters (without causing orphan removal)
        entity.getClusters().addAll(
                dto.clusters().stream()
                .map(commonService::loadCluster)
                .collect(Collectors.toSet()));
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
