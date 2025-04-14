package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.ClusterRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ClusterService {

    private final ClusterRepository clusterRepository;
    private final CommonService commonService;

    @Autowired
    public ClusterService(ClusterRepository clusterRepository, CommonService commonService) {
        this.clusterRepository = clusterRepository;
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

    public Cluster saveCluster(Cluster cluster) {
        if(cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }

        Userx currentUser = commonService.getAuthenticatedUser();
        if (cluster.isNew()) {
            cluster.setCreatedBy(currentUser);
        }
        cluster.setUpdatedBy(currentUser);

        return clusterRepository.save(cluster);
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
        deleteCluster(cluster.getId());
    }
}