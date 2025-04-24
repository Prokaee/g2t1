package at.qe.skeleton.logger;

import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class BuildingLogger extends UpdateLogger {
    private final CommonService commonService;

    public BuildingLogger(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public Diff getDiff(Persistable<Long> building) {
        return javers.compare(commonService.loadBuilding(building.getId()), building);
    }
}
