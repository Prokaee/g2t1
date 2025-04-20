package at.qe.skeleton.logger;

import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.springframework.data.domain.Persistable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LogFactory {
    private final Map<Class<? extends Persistable<Long>>, UpdateLogger> logs = new HashMap<>();

    public LogFactory(BuildingService buildingService, CommonService commonService, PlaylistService playlistService, UserxService userxService, NetworkService networkService, RoomService roomService, SpeakerService SpeakerService, SongService SongService) {
        logs.put(Building.class, new BuildingLogger(commonService));
        logs.put(Cluster.class, new ClusterLogger(commonService));
        logs.put(Network.class, new NetworkLogger(commonService));
        logs.put(Playlist.class, new PlaylistLogger(commonService));
        logs.put(Room.class, new RoomLogger(commonService));
        logs.put(Song.class, new SongLogger(commonService));
        logs.put(Speaker.class, new SpeakerLogger(commonService));
        logs.put(Userx.class, new UserxLogger(commonService));
    }

    public UpdateLogger getLog(Persistable<Long> persistable) {
        return logs.get(persistable.getClass());
    }
}
