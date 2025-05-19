package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between SpeakerCreateDTO and Speaker.
 */
@Service
public class SpeakerCreateMapper implements DTOMapper<Speaker, SpeakerCreateDTO> {
    private final CommonService commonService;

    @Autowired
    public SpeakerCreateMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public SpeakerCreateDTO mapTo(Speaker entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Speaker mapFrom(SpeakerCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("SpeakerDTO cannot be null.");
        }
        Speaker speaker = new Speaker();

        Function<Long, Room> roomLoader = commonService::loadRoom;
        speaker.setRoom((Room) commonService.loadSafe(roomLoader, dto.room(), LoadType.STRICT, Room.class));

        Function<Long, SensorStation> sensorStationLoader = commonService::loadSensorStation;
        speaker.setSensorStation((SensorStation) commonService.loadSafe(sensorStationLoader, dto.sensorStation()));
        return speaker;
    }
}
