package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SpeakerCreateMapper implements DTOMapper<Speaker, SpeakerCreateDTO> {
    private final RoomService roomService;
    private final SensorStationService sensorStationService;

    @Autowired
    public SpeakerCreateMapper(RoomService roomService, SensorStationService sensorStationService) {
        this.roomService = roomService;
        this.sensorStationService = sensorStationService;
    }

    @Override
    public SpeakerCreateDTO mapTo(Speaker entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Speaker mapFrom(SpeakerCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Speaker speaker = new Speaker();
        speaker.setRoom(roomService.loadRoom(dto.room()));
        speaker.setSensorStation(sensorStationService.loadSensorStation(dto.sensorStation()));
        return speaker;
    }
}
