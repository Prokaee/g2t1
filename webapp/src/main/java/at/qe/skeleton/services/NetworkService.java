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

/**
 * Service for accessing and manipulating network data.
 */
@Service
public class NetworkService {
    private final NetworkRepository networkRepository;
    private final CommonService commonService;
    private final ClusterService clusterService;
    private final UserxRepository userxRepository;

    @Autowired
    public NetworkService(NetworkRepository networkRepository, CommonService commonService, ClusterService clusterService, UserxRepository userxRepository) {
        this.networkRepository = networkRepository;
        this.commonService = commonService;
        this.clusterService = clusterService;
        this.userxRepository = userxRepository;
    }

    /**
     * Returns a set of all networks.
     *
     * @return the network set
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Network> getAllNetworks() {
        return Set.copyOf(networkRepository.findAll());
    }

    /**
     * Returns all networks of the currently authenticated user.
     *
     * @return the set of networks of the authenticated user
     */
    public Set<Network> getAllNetworksOfUser() {
        return commonService.getAuthenticatedUser().getNetworks();
    }

    /**
     * Saves a network. Updates an existing network, or creates a new one.
     * For new networks, create authorization is checked.
     * Also assigns creator and updater information.
     *
     * @param network the network to save
     * @return the saved network
     */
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

    /**
     * Deletes a network by id.
     *
     * @param id the network id to delete
     */
    private void deleteNetwork(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Network id cannot be null");
        }
        commonService.loadNetwork(id, AccessControlOperation.DELETE);
        networkRepository.deleteById(id);
    }

    /**
     * Deletes a network.
     *
     * @param network the network to delete
     */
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

    /**
     * Activates ecoMode for all clusters of the given network.
     *
     * @param id the network id
     */
    public void activateEcoMode(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.activateEcoMode(c.getId()));
    }

    /**
     * Deactivates ecoMode for all clusters of the given network.
     *
     * @param id the network id
     */
    public void deactivateEcoMode(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateEcoMode(c.getId()));
    }

    /**
     * Activates timed playback for all clusters of the given network.
     *
     * @param id the network id
     */
    public void activateTimedPlayback(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.activateTimedPlayback(c.getId()));
    }

    /**
     * Deactivates timed playback for all clusters of the given network.
     *
     * @param id the network id
     */
    public void deactivateTimedPlayback(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateTimedPlayback(c.getId()));
    }

    /**
     * Activates night mode for all clusters of the given network.
     *
     * @param id the network id
     */
    public void activateNightMode(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.activateNightMode(c.getId()));
    }

    /**
     * Deactivates night mode for all clusters of the given network.
     *
     * @param id the network id
     */
    public void deactivateNightMode(Long id) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.deactivateNightMode(c.getId()));
    }

    /**
     * Configures the night mode start and end time for all clusters of the given network.
     *
     * @param id the network id
     * @param start the start time of night mode
     * @param end the end time of night mode
     */
    public void configureNightMode(Long id, LocalTime start, LocalTime end) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(cluster -> clusterService.configureNightMode(cluster.getId(), start, end));
    }

    /**
     * Configures ecoMode duration for all clusters of the given network.
     *
     * @param id the network id
     * @param duration the ecoMode duration
     */
    public void configureEcoMode(Long id, Duration duration) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.configureEcoMode(c.getId(), duration));
    }

    /**
     * Configures timed playback for all clusters of the given network.
     *
     * @param id the network id
     * @param start the start time for timed playback
     */
    public void configureTimedPlayback(Long id, LocalTime start) {
        commonService.loadNetwork(id, AccessControlOperation.UPDATE);
        clusterService.getAllClustersByNetwork(id).forEach(c -> clusterService.configureTimedPlayback(c.getId(), start));
    }

}