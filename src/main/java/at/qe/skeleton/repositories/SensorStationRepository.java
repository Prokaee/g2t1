package at.qe.skeleton.repositories;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;

import java.util.List;

///Repository for SensorStation-Model, all methods are implemented by Spring - therefore no testing

public interface SensorStationRepository extends AbstractRepository<SensorStation, Long> {

    List<SensorStation> findByRoom(Room room);

    List<SensorStation> findByRaspberryPi(RaspberryPi raspberryPi);

}
