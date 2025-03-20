package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Building;

import java.util.Optional;

///Repository for Building-Model, all methods are implemented by Spring - therefore no testing

public interface BuildingRepository extends AbstractRepository<Building, Long> {

    Optional<Building> findByName(String name);

}
