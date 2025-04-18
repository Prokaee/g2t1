package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Network;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NetworkRepository extends AbstractRepository<Network, Long> {

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Network")
    void deleteAll();
}