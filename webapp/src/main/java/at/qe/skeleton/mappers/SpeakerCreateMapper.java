package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
            return null;
        }
        Speaker speaker = new Speaker();
        speaker.setRoom(commonService.loadRoom(dto.room()));
        speaker.setSensorStation(commonService.loadSensorStation(dto.sensorStation()));
        return speaker;
    }
}
