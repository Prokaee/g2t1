package at.qe.skeleton.logger;

import at.qe.skeleton.services.BuildingService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class BuildingLogger extends UpdateLogger {
    private final BuildingService buildingService;

    public BuildingLogger(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @Override
    public Diff getDiff(Persistable<Long> building) {
        return javers.compare(buildingService.loadBuilding(building.getId()), building);
    }
}
