package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between SpeakerDTO and Speaker.
 */
@Service
public class SpeakerMapper implements DTOMapper<Speaker, SpeakerDTO> {
    private final CommonService commonService;

    @Autowired
    public SpeakerMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public SpeakerDTO mapTo(Speaker entity) {
        if (entity == null) {
            return null;
        }
        return new SpeakerDTO(
                entity.getId(),
                entity.getRoom().getId(),
                entity.getSensorStation().getId()
        );
    }

    @Override
    public Speaker mapFrom(SpeakerDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("SpeakerDTO cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("SpeakerDTO.id cannot be null");
        }
        Function<Long, Speaker> speakerLoader = commonService::loadSpeaker;
        Speaker speaker = (Speaker) commonService.loadSafe(speakerLoader, dto.id(), LoadType.STRICT, Speaker.class);

        Function<Long, Room> roomLoader = commonService::loadRoom;
        speaker.setRoom((Room) commonService.loadSafe(roomLoader, dto.room(), LoadType.STRICT, Room.class));

        Function<Long, SensorStation> sensorStationLoader = commonService::loadSensorStation;
        speaker.setSensorStation((SensorStation) commonService.loadSafe(sensorStationLoader, dto.sensorStation()));
        return speaker;
    }
}
