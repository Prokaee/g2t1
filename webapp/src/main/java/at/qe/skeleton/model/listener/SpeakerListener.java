package at.qe.skeleton.model.listener;

import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.Speaker;
import jakarta.persistence.PreRemove;
/**
 * JPA entity listener for the {@link Speaker} entity.
 *
 * Handles lifecycle events of Speaker entities to maintain consistency
 * between Speaker and SensorStation relationships.
 */
public class SpeakerListener {
    @PreRemove
    public void preRemoveSpeaker(Speaker speaker) {
        SensorStation sensorStation = speaker.getSensorStation();
        if (sensorStation != null) {
            sensorStation.getSpeakers().remove(speaker);

        }
    }
}
