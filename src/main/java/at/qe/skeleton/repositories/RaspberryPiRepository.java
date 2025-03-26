package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;

import java.util.List;

///Repository for RaspberryPi-Model, all methods are implemented by Spring - therefore no testing

public interface RaspberryPiRepository extends AbstractRepository<RaspberryPi, Long> {

    List<RaspberryPi> findByCluster(Cluster cluster);

}
