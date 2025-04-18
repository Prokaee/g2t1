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

    public LogFactory(BuildingService buildingService, ClusterService clusterService, PlaylistService playlistService, UserxService userxService, NetworkService networkService, RoomService roomService, SpeakerService SpeakerService, SongService SongService) {
        logs.put(Building.class, new BuildingLogger(buildingService));
        logs.put(Cluster.class, new ClusterLogger(clusterService));
        logs.put(Network.class, new NetworkLogger(networkService));
        logs.put(Playlist.class, new PlaylistLogger(playlistService));
        logs.put(Room.class, new RoomLogger(roomService));
        logs.put(Song.class, new SongLogger(SongService));
        logs.put(Speaker.class, new SpeakerLogger(SpeakerService));
        logs.put(Userx.class, new UserxLogger(userxService));
    }

    public UpdateLogger getLog(Persistable<Long> persistable) {
        return logs.get(persistable.getClass());
    }
}
