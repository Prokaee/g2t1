package at.qe.skeleton.services;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.NetworkRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class NetworkService {
    private final NetworkRepository networkRepository;
    private final CommonService commonService;

    @Autowired
    public NetworkService(NetworkRepository networkRepository, CommonService commonService) {
        this.networkRepository = networkRepository;
        this.commonService = commonService;
    }

    public Set<Network> getAllNetworks() {
        return Set.copyOf(networkRepository.findAll());
    }

    public Network loadNetwork(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }

        return networkRepository.findByIdWithUsersAndClusters(id).orElseThrow(
                () -> new EntityNotFoundException("Network with id " + id + " not found")
        );
    }

    public Network saveNetwork(Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network cannot be null");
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
        networkRepository.deleteById(id);
    }

    public void deleteNetwork(Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network cannot be null");
        }
        deleteNetwork(network.getId());
    }
}