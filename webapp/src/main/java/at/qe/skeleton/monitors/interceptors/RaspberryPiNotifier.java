package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.model.Cluster;
import org.aspectj.lang.JoinPoint;

import java.util.Set;

public interface RaspberryPiNotifier {
    void notifyRaspberryPi(Set<Cluster> cluster);
}
