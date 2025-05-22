package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.exceptions.UnknownException;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;

/**
 * Mapping between SensorStationDTO and SensorStation.
 */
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
                entity.getRoom() != null
                        ? entity.getRoom().getId()
                        : null,
                entity.getRaspberryPi() != null
                        ? entity.getRaspberryPi().getId()
                        : null,
                entity.getGenerateId()
        );
    }

    @Override
    public SensorStation mapFrom(SensorStationDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("SensorStationDTO cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("SensorStationDTO.id cannot be null");
        }

        Function<Long, SensorStation> sensorStationLoader = commonService::loadSensorStation;
        SensorStation sensorStation = (SensorStation) commonService.loadSafe(sensorStationLoader, dto.id(), LoadType.STRICT, SensorStation.class);

        Function<Long, Room> roomLoader = commonService::loadRoom;
        sensorStation.setRoom((Room) commonService.loadSafe(roomLoader, dto.room()));

        Function<Long, RaspberryPi> raspberryPiLoader = commonService::loadRaspberryPi;
        sensorStation.setRaspberryPi((RaspberryPi) commonService.loadSafe(raspberryPiLoader, dto.raspberryPi(), LoadType.STRICT, RaspberryPi.class));
        return sensorStation;
    }
}
