package at.qe.skeleton.services;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.NetworkRepository;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;

@Service
public class NetworkService {
    private final NetworkRepository networkRepository;
    private final CommonService commonService;
    private final ClusterService clusterService;
    private final UserxService userxService;
    private final UserxRepository userxRepository;

    @Autowired
    public NetworkService(NetworkRepository networkRepository, CommonService commonService, ClusterService clusterService, UserxService userxService, UserxRepository userxRepository) {
        this.networkRepository = networkRepository;
        this.commonService = commonService;
        this.clusterService = clusterService;
        this.userxService = userxService;
        this.userxRepository = userxRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Network> getAllNetworks() {
        return Set.copyOf(networkRepository.findAll());
    }

    public Set<Network> getAllNetworksOfUser() {
        return commonService.getAuthenticatedUser().getNetworks();
    }

    public Network saveNetwork(Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network cannot be null");
        }
        if(!network.isNew()){
            commonService.loadNetwork(network.getId(), AccessControlOperation.UPDATE);
        }
        else {
            commonService.authorizeCreateOperation(network);
        }
        Userx currentUser = commonService.getAuthenticatedUser();
        if (network.isNew()) {
            network.setCreatedBy(currentUser);
        }
        network.setUpdatedBy(currentUser);

        return networkRepository.save(network);
    }

    private void deleteNetwork(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Network id cannot be null");
        }
        commonService.loadNetwork(id, AccessControlOperation.DELETE);
        networkRepository.deleteById(id);
    }

    public void deleteNetwork(Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network cannot be null");
        }
        network.getUsers().forEach(userx -> {
            userx.getNetworks().remove(network);
            userxRepository.save(userx);
        });
        network.getUsers().clear();
        deleteNetwork(network.getId());
    }

    public void activateEcoMode(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(network.getId()).forEach(c -> clusterService.activateEcoMode(c.getId()));
    }

    public void deactivateEcoMode(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateEcoMode(c.getId()));
    }

    public void activateTimedPlayback(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.activateTimedPlayback(c.getId()));
    }

    public void deactivateTimedPlayback(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateTimedPlayback(c.getId()));
    }

    public void activateNightMode(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.activateNightMode(c.getId()));
    }

    public void deactivateNightMode(Long id) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateNightMode(c.getId()));
    }

    public void configureNightMode(Long id, LocalTime start, LocalTime end) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(cluster -> clusterService.configureNightMode(cluster.getId(), start, end));
    }

    public void configureEcoMode(Long id, Duration duration) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.configureEcoMode(c.getId(), duration));
    }

    public void configureTimedPlayback(Long id, LocalTime start) {
        Network network = commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(network.getId()).forEach(c -> clusterService.configureTimedPlayback(c.getId(), start));
    }

}