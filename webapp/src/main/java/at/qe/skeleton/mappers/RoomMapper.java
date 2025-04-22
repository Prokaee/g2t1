package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {
    private final RoomService roomService;
    private final BuildingService buildingService;
    private final ClusterService clusterService;
    private final SensorStationService sensorStationService;
    private final SpeakerService speakerService;
    private final CommonService commonService;

    @Autowired
    public RoomMapper(RoomService roomService, BuildingService buildingService, ClusterService clusterService, SensorStationService sensorStationService, SpeakerService speakerService, CommonService commonService) {
        this.roomService = roomService;
        this.buildingService = buildingService;
        this.clusterService = clusterService;
        this.sensorStationService = sensorStationService;
        this.speakerService = speakerService;
        this.commonService = commonService;
    }

    @Override
    public RoomDTO mapTo(Room entity) {
        if (entity == null) {
            return null;
        }
        return new RoomDTO(
                entity.getId(),
                entity.getName(),
                entity.getNightModeEnabled(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getBuilding().getId(),
                entity.getCluster().getId(),
                entity.getSpeakers().stream().map(Speaker::getId).collect(Collectors.toSet()),
                entity.getSensorStations().stream().map(SensorStation::getId).collect(Collectors.toSet()),
                entity.isEcoModeEnabled(),
                entity.getEcoModeCooldown(),
                entity.isTimedPlaybackEnabled(),
                entity.getTimedPlaybackStart()
        );
    }

    @Override
    public Room mapFrom(RoomDTO dto) {
        if (dto == null) {
            return null;
        }
        Room room = new Room();
        if (dto.id() != null) {
            room = commonService.loadRoom(dto.id());
        }
        room.setName(dto.name());
        room.setNightModeEnabled(dto.nightModeEnabled());
        room.setStartTime(dto.startTime());
        room.setEndTime(dto.endTime());
        room.setBuilding(commonService.loadBuilding(dto.building()));
        room.setCluster(commonService.loadCluster(dto.cluster()));
        room.getSensorStations().clear();
        room.getSensorStations().addAll(
                dto.sensorStations().stream().map(commonService::loadSensorStation).collect(Collectors.toSet())
        );
        room.getSpeakers().clear();
        room.getSpeakers().addAll(
                (dto.speakers().stream().map(commonService::loadSpeaker).collect(Collectors.toSet()))
        );
        room.setEcoModeEnabled(dto.ecoModeEnabled());
        room.setEcoModeCooldown(dto.ecoModeCooldown());
        room.setTimedPlaybackEnabled(dto.timedPlaybackEnabled());
        room.setTimedPlaybackStart(dto.timedPlaybackStart());
        return room;
    }
}
