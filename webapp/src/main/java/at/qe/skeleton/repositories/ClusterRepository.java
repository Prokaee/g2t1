package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;

public interface ClusterRepository extends AbstractRepository<Cluster, Long> {
    void deleteById(Long id);
}