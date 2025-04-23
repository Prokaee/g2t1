package at.qe.skeleton.services;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.NetworkRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ClusterService {

    private final ClusterRepository clusterRepository;
    private final NetworkRepository networkRepository;
    private final CommonService commonService;

    @Autowired
    public ClusterService(ClusterRepository clusterRepository, NetworkRepository networkRepository, CommonService commonService) {
        this.clusterRepository = clusterRepository;
        this.networkRepository = networkRepository;
        this.commonService = commonService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Set<Cluster> getAllClusters() {
        return Set.copyOf(clusterRepository.findAll());
    }

    public List<Playlist> getPlaylistsOfCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        Cluster cluster = commonService.loadCluster(id);
        return List.of(cluster.getPlaylist1(), cluster.getPlaylist2());
    }

    public Cluster saveCluster(Cluster cluster) {
        if(cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }
        Userx currentUser = commonService.getAuthenticatedUser();
        if (cluster.isNew()) {
            cluster.setCreatedBy(currentUser);
            commonService.authorizeCreateOperation(cluster);
        }
        else {
            commonService.loadCluster(cluster.getId(), AccessControlOperation.UPDATE);
        }
        cluster.setUpdatedBy(currentUser);
        cluster.getRooms().forEach(r -> r.setCluster(cluster));
        cluster.getRaspberryPis().forEach(r -> r.setCluster(cluster));
        cluster.getNetwork().getClusters().add(cluster);
        return clusterRepository.save(cluster);
    }

    private void deleteCluster(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Cluster id cannot be null");
        }
        //load cluster to verify action
        commonService.loadCluster(id, AccessControlOperation.DELETE);
        clusterRepository.deleteById(id);
    }

    public void deleteCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }
        if (cluster.getNetwork() == null) {
            throw new IllegalStateException("Network cannot be null");
        }
        Network network = cluster.getNetwork();
        network.getClusters().remove(cluster);
        deleteCluster(cluster.getId());
        networkRepository.save(network);
    }

    public Cluster mergeClusters(Long id1, Long id2, Cluster result) {
        if (id1 == null || id2 == null) {
            throw new IllegalArgumentException("Cluster cannot be null");
        }

        Cluster intoCluster = commonService.loadCluster(id1, AccessControlOperation.UPDATE);
        Cluster fromCluster = commonService.loadCluster(id2, AccessControlOperation.UPDATE);

        result.getRooms().forEach(room -> room.setCluster(result));
        result.getNetwork().getClusters().add(result);
        result.getRaspberryPis().forEach(raspberryPi -> raspberryPi.setCluster(result));
        Cluster ret = saveCluster(result);

        deleteCluster(fromCluster.getId());
        deleteCluster(intoCluster.getId());
        return ret;
    }

    public Cluster autoMergeClusters(Long id1, Long id2) {
        if (id1 == null || id2 == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }

        Cluster intoCluster = commonService.loadCluster(id1, AccessControlOperation.UPDATE);
        Cluster fromCluster = commonService.loadCluster(id2, AccessControlOperation.UPDATE);

        intoCluster.setUpdatedBy(commonService.getAuthenticatedUser());
        intoCluster.getRooms().addAll(fromCluster.getRooms());
        intoCluster.getRaspberryPis().addAll(fromCluster.getRaspberryPis());

        intoCluster.getNetwork().getClusters().add(intoCluster);
        intoCluster.getRaspberryPis().forEach(raspberryPi -> raspberryPi.setCluster(intoCluster));
        intoCluster.getRooms().forEach(room -> room.setCluster(intoCluster));
        Cluster result = saveCluster(intoCluster);

        deleteCluster(fromCluster.getId());
        return result;
    }

    public Cluster splitCluster(Long id, Cluster splitCluster) {
        if (id == null || splitCluster == null) {
            throw new IllegalArgumentException("Id and Cluster cannot be null");
        }
        saveCluster(splitCluster);
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);

        cluster.getRooms().removeAll(splitCluster.getRooms());
        cluster.getRaspberryPis().removeAll(splitCluster.getRaspberryPis());
        return saveCluster(cluster);
    }

    public void activateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setEcoModeEnabled(true));
    }

    public void deactivateEcoMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setEcoModeEnabled(false));
    }

    public void activateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setTimedPlaybackEnabled(true));
    }

    public void deactivateTimedPlayback(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setTimedPlaybackEnabled(false));
    }

    public void activateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setNightModeEnabled(true));
    }

    public void deactivateNightMode(Long id) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms().forEach(r -> r.setNightModeEnabled(false));
    }

    public void configureNightMode(Long id, LocalTime start, LocalTime end) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setStartTime(start);
                    room.setEndTime(end);
                });
    }

    public void configureTimedPlayback(Long id, LocalTime start) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setTimedPlaybackStart(start);
                });
    }

    public void configureEcoMode(Long id, Duration duration) {
        Cluster cluster = commonService.loadCluster(id, AccessControlOperation.UPDATE);
        cluster.getRooms()
                .forEach(room -> {
                    room.setEcoModeCooldown(duration);
                });
    }
}
