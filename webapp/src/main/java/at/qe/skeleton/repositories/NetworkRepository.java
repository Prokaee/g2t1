package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Network;

public interface NetworkRepository extends AbstractRepository<Network, Long> {
    void deleteById(Long id);
}