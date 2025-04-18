package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationCreateMapper implements DTOMapper<SensorStation, SensorStationCreateDTO> {
    private final RaspberryPiService raspberryPiService;
    private final RoomService roomService;

    @Autowired
    public SensorStationCreateMapper(RaspberryPiService raspberryPiService, RoomService roomService) {
        this.raspberryPiService = raspberryPiService;
        this.roomService = roomService;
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
        sensorStation.setRoom(roomService.loadRoom(dto.room()));
        sensorStation.setRaspberryPi(raspberryPiService.loadRaspberryPi(dto.raspberryPi()));
        return sensorStation;
    }
}
