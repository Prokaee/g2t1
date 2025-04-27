package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Playlist;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository extends AbstractRepository<Building, Long> {
    @EntityGraph(attributePaths = {"rooms"})
    Optional<Building> findById(Long id);

    @EntityGraph(attributePaths = {"rooms"})
    List<Building> findAll();

    Optional<Building> findByName(String name);

    @Modifying
    void deleteById(Long id);

    @Modifying
    @Query("DELETE FROM Cluster")
    void deleteAll();
}
