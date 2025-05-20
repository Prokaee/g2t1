package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Cluster;

import java.util.Set;

/**
 * Interface defining notification behavior related to RaspberryPi entities.
 * <p>
 * Implementations are responsible for notifying relevant parties or systems
 * about events or changes related to a set of {@link Cluster} instances
 * associated with RaspberryPi devices.
 * </p>
 */
public interface RaspberryPiNotifier {
    /**
     * Sends notifications based on the provided set of clusters.
     *
     * @param clusters a set of {@link Cluster} instances related to RaspberryPi entities
     */
    void notifyRaspberryPi(Set<Cluster> clusters);
}
