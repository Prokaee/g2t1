package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between SensorStationCreateDTO and SensorStation.
 */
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
            throw new IllegalArgumentException("SensorStationCreateDTO cannot be null");
        }
        SensorStation sensorStation = new SensorStation();

        Function<Long, Room> roomLoader = commonService::loadRoom;
        sensorStation.setRoom((Room) commonService.loadSafe(roomLoader, dto.room(), LoadType.STRICT, Room.class));

        Function<Long, RaspberryPi> raspberryPiLoader = commonService::loadRaspberryPi;
        sensorStation.setRaspberryPi((RaspberryPi) commonService.loadSafe(raspberryPiLoader, dto.raspberryPi()));
        return sensorStation;
    }
}
