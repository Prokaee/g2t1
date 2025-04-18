package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.RaspberryPiService;
import at.qe.skeleton.services.RoomService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorStationMapper implements DTOMapper<SensorStation, SensorStationDTO> {
    private final SensorStationService sensorStationService;
    private final RoomService roomService;
    private final RaspberryPiService raspberryPiService;

    @Autowired
    public SensorStationMapper(SensorStationService sensorStationService, RoomService roomService, RaspberryPiService raspberryPiService) {
        this.sensorStationService = sensorStationService;
        this.roomService = roomService;
        this.raspberryPiService = raspberryPiService;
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
            sensorStation = sensorStationService.loadSensorStation(dto.id());
        }
        sensorStation.setRoom(roomService.loadRoom(dto.room()));
        sensorStation.setRaspberryPi(raspberryPiService.loadRaspberryPi(dto.raspberryPi()));
        return sensorStation;
    }
}
