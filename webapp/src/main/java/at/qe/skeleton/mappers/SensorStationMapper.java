package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationMapper implements DTOMapper<SensorStation, SensorStationDTO> {
    private final CommonService commonService;

    @Autowired
    public SensorStationMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public SensorStationDTO mapTo(SensorStation entity) {
        if (entity == null) {
            return null;
        }
        return new SensorStationDTO(
                entity.getId(),
                entity.getRoom().getId(),
                entity.getRaspberryPi().getId()
        );
    }

    @Override
    public SensorStation mapFrom(SensorStationDTO dto) {
        if (dto == null) {
            return null;
        }
        SensorStation sensorStation = new SensorStation();
        if (dto.id() != null) {
            sensorStation = commonService.loadSensorStation(dto.id());
        }
        sensorStation.setRoom(commonService.loadRoom(dto.room()));
        sensorStation.setRaspberryPi(commonService.loadRaspberryPi(dto.raspberryPi()));
        return sensorStation;
    }
}
