package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationCreateMapper implements DTOMapper<SensorStation, SensorStationCreateDTO> {
    private final CommonService commonService;

    @Autowired
    public SensorStationCreateMapper( CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public SensorStationCreateDTO mapTo(SensorStation entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public SensorStation mapFrom(SensorStationCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        SensorStation sensorStation = new SensorStation();
        sensorStation.setRoom(commonService.loadRoom(dto.room()));
        sensorStation.setRaspberryPi(commonService.loadRaspberryPi(dto.raspberryPi()));
        return sensorStation;
    }
}
