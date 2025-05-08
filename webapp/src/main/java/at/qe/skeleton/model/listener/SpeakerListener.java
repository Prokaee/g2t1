package at.qe.skeleton.model.listener;

import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import jakarta.persistence.PreRemove;

public class SpeakerListener {


    @PreRemove
    public void preRemoveSpeaker(Speaker speaker) {
        SensorStation sensorStation = speaker.getSensorStation();
        if (sensorStation != null) {
            sensorStation.getSpeakers().remove(speaker);

        }
    }
}
