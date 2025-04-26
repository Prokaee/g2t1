package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {
    private final CommonService commonService;

    @Autowired
    public RoomMapper(CommonService commonService) {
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
                entity.getBuilding() != null
                        ? entity.getBuilding().getId()
                        : null,
                entity.getCluster() != null
                        ? entity.getCluster().getId()
                        : null,
                entity.getSpeakers() != null
                        ? entity.getSpeakers().stream().map(Speaker::getId).collect(Collectors.toSet())
                        : Set.of(),
                entity.getSensorStations() != null
                        ? entity.getSensorStations().stream().map(SensorStation::getId).collect(Collectors.toSet())
                        : Set.of(),
                entity.isEcoModeEnabled(),
                entity.getEcoModeCooldown(),
                entity.isTimedPlaybackEnabled(),
                entity.getTimedPlaybackStart()
        );
    }

    @Override
    public Room mapFrom(RoomDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Room DTO cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("RoomDTO.id cannot be null");
        }
        Function<Long, Room> roomLoader = commonService::loadRoom;
        Room room = (Room) commonService.loadSafe(roomLoader, dto.id(), LoadType.STRICT, Room.class);

        Function<Long, Building> buildingLoader = commonService::loadBuilding;
        room.setBuilding((Building) commonService.loadSafe(buildingLoader, dto.building(), LoadType.STRICT, Building.class));

        Function<Long, Cluster> clusterLoader = commonService::loadCluster;
        room.setCluster((Cluster) commonService.loadSafe(clusterLoader, dto.id()));

        Function<Long, SensorStation> sensorStationLoader = commonService::loadSensorStation;
        room.getSensorStations().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        room.getSensorStations().addAll(
                dto.sensorStations().stream()
                        .map(s -> (SensorStation) commonService.loadSafe(sensorStationLoader, s))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );

        Function<Long, Speaker> speakerLoader = commonService::loadSpeaker;
        room.getSpeakers().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        room.getSpeakers().addAll(
                (dto.speakers().stream()
                        .map(s -> (Speaker) commonService.loadSafe(speakerLoader, s))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
        );

        room.setEcoModeEnabled(dto.ecoModeEnabled());
        room.setEcoModeCooldown(dto.ecoModeCooldown());
        room.setTimedPlaybackEnabled(dto.timedPlaybackEnabled());
        room.setTimedPlaybackStart(dto.timedPlaybackStart());

        room.setNightModeEnabled(dto.nightModeEnabled());
        room.setStartTime(dto.startTime());
        room.setEndTime(dto.endTime());

        room.setName(dto.name());

        return room;
    }
}
