package at.qe.skeleton.logger;

import at.qe.skeleton.services.RoomService;
import org.javers.core.diff.Diff;
import org.springframework.data.domain.Persistable;

public class RoomLogger extends UpdateLogger {
    private final RoomService roomService;

    public RoomLogger(RoomService roomService) {
        this.roomService = roomService;
    }

    @Override
    public Diff getDiff(Persistable<Long> persistable) {
        return javers.compare(roomService.loadRoom(persistable.getId()), roomService);
    }
}
