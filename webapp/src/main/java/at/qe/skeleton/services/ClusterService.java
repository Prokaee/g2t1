package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.NetworkRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ClusterService {

    private final ClusterRepository clusterRepository;
    private final NetworkRepository networkRepository;
    private final CommonService commonService;

    @Autowired
    public ClusterService(ClusterRepository clusterRepository, NetworkRepository networkRepository, CommonService commonService) {
        this.clusterRepository = clusterRepository;
        this.networkRepository = networkRepository;
        this.commonService = commonService;
    }

    public Set<Cluster> getAllClusters() {
        return Set.copyOf(clusterRepository.findAll());
    }

    public Cluster loadCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }

        return clusterRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Cluster with id " + id + " not found"));
    }

    public void saveCluster(Cluster cluster) {
        if(cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }

        Userx currentUser = commonService.getAuthenticatedUser();
        if (cluster.isNew()) {
            cluster.setCreatedBy(currentUser);
        }
        cluster.setUpdatedBy(currentUser);

        clusterRepository.save(cluster);
    }

    private void deleteCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Cluster id cannot be null");
        }
        clusterRepository.deleteById(id);
    }

    public void deleteCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }
        if (cluster.getNetwork() == null) {
            throw new IllegalStateException("Network cannot be null");
        }
        Network network = cluster.getNetwork();
        network.getClusters().remove(cluster);
        deleteCluster(cluster.getId());
        networkRepository.save(network);
    }
}