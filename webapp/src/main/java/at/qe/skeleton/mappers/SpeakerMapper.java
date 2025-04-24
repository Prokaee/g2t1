package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import at.qe.skeleton.services.SpeakerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
            return null;
        }
        Speaker speaker = new Speaker();
        if (dto.id() != null) {
            speaker = commonService.loadSpeaker(dto.id());
        }
        speaker.setRoom(commonService.loadRoom(dto.room()));
        speaker.setSensorStation(commonService.loadSensorStation(dto.sensorStation()));
        return speaker;
    }
}
