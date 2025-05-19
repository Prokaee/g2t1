package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.monitors.updaters.RaspberryPiUpdater;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.repositories.RaspberryPiRepository;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RaspberryPiService {
    private final RaspberryPiRepository raspberryPiRepository;
    private final Map<Long, String> raspberryPiToIpMap = new HashMap<>();

    private final ClusterRepository clusterRepository;

    private final CommonService commonService;

    private final RaspberryPiUpdater raspberryPiUpdater;

    private final EntityNotificationService entityNotificationService;

    @Autowired
    public RaspberryPiService(RaspberryPiRepository raspberryPiRepository, ClusterRepository clusterRepository, CommonService commonService, RaspberryPiUpdater raspberryPiUpdater, EntityNotificationService entityNotificationService) {
        this.raspberryPiRepository = raspberryPiRepository;
        this.clusterRepository = clusterRepository;
        this.commonService = commonService;
        this.raspberryPiUpdater = raspberryPiUpdater;
        this.entityNotificationService = entityNotificationService;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<RaspberryPi> findAll() {
        return raspberryPiRepository.findAll();
    }

    public Set<RaspberryPi> findByCluster(Cluster cluster) {
        return cluster.getRaspberryPis();
    }

    public Set<RaspberryPi> getAllVisibleRaspberryPis() {
        Set<RaspberryPi> visibleRaspberryPis = new HashSet<>();
        Set<RaspberryPi> allRaspberryPis = new HashSet<>(raspberryPiRepository.findAll());
        allRaspberryPis.forEach(raspberryPi -> {
            try{
                commonService.loadRaspberryPi(raspberryPi.getId());
                visibleRaspberryPis.add(raspberryPi);
            }
            catch (SecurityException ignored){}
        });
        return visibleRaspberryPis;
    }

    public RaspberryPi saveRaspberryPi(RaspberryPi raspberryPi) {
        RaspberryPi original;
        Cluster newCluster = commonService.loadCluster(raspberryPi.getCluster().getId());
        if(raspberryPi.isNew()){
            commonService.authorizeCreateOperation(raspberryPi);
            original = raspberryPi;
        }
        else{
            commonService.loadRaspberryPi(raspberryPi.getId(), AccessControlOperation.UPDATE);
            original = (RaspberryPi) commonService.loadFresh(commonService::loadRaspberryPi, raspberryPi.getId());

            Cluster originalCluster = commonService.loadCluster(original.getCluster().getId());
            originalCluster.getRaspberryPis().remove(original);
            clusterRepository.save(originalCluster);

            original.setCluster(raspberryPi.getCluster());
            original.setSensorStations(raspberryPi.getSensorStations());
        }
        newCluster.getRaspberryPis().add(original);
        raspberryPiRepository.save(original);
        clusterRepository.save(newCluster);
        return original;
    }

    private void deleteRaspberryPi(Long id) {
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(id, AccessControlOperation.DELETE);
        Cluster cluster = commonService.loadCluster(raspberryPi.getCluster().getId());
        cluster.getRaspberryPis().remove(raspberryPi);
        raspberryPiRepository.delete(raspberryPi);
        clusterRepository.save(cluster);
    }

    public void deleteRaspberryPi(RaspberryPi raspberryPi) {
        deleteRaspberryPi(raspberryPi.getId());
    }

    public RaspberryPi findRaspberryPiByGeneratedId(Long generatedId) {
        if (generatedId == null) {
            throw new IllegalArgumentException("Generated Id cannot be null");
        }
        return raspberryPiRepository.findByGenerateId(generatedId).orElseThrow(
                () -> new EntityNotFoundException("RaspberryPi with generated id " + generatedId + " not found")
        );
    }

//    public RaspberryPi saveRaspberryPi(RaspberryPi raspberryPi) {
//        if (raspberryPi == null) {
//            throw new IllegalArgumentException("RaspberryPi cannot be null");
//        }
//        if (raspberryPi.isNew()) {
//            raspberryPi.setGenerateId(null);
//        }
//        raspberryPi.getCluster().getRaspberryPis().add(raspberryPi);
//        raspberryPi.getSensorStations().forEach(station -> station.setRaspberryPi(raspberryPi));
//        return raspberryPiRepository.save(raspberryPi);
//    }

    private void grantArtificialPermissions(Long generatedId) {
        Set<UserxRole> authorities = Set.of(UserxRole.SYSTEM_ADMIN);
        Authentication authentication = new UsernamePasswordAuthenticationToken(generatedId.toString(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    public RaspberryPi registerRaspberryPi(Long generatedId, String ip) {
        if (generatedId == null) {
            throw new IllegalArgumentException("Generated Id cannot be null");
        }
        RaspberryPi raspberryPi = findRaspberryPiByGeneratedId(generatedId);
        grantArtificialPermissions(generatedId);
        raspberryPi.setIpAddress(ip);
        raspberryPiToIpMap.put(generatedId, ip);
        return saveRaspberryPi(raspberryPi);
    }

    public void loginRaspberryPi(Long generatedId) {
        RaspberryPi raspberryPi = findRaspberryPiByGeneratedId(generatedId);
        grantArtificialPermissions(generatedId);
    }

    public void synchronizeRaspberryPi(Long id){
        RaspberryPi raspberryPi = findRaspberryPiByGeneratedId(id);
        commonService.loadRaspberryPi(raspberryPi.getId());
        raspberryPiUpdater.handleSingleNotificationRequest(raspberryPi, "raspberry-pi");
    }

    /*public void confirmSynchronization(Long id){
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(id);
        EntityNotification notification = new EntityNotification("RaspberryPi synchronized", raspberryPi.getClass().getSimpleName(), Inbox.NETWORK_ADMINISTRATION);
        String body = "Raspberry Pi with id %s of cluster %s has been successfully synchronized";
        try{
            Long networkId = raspberryPi.getCluster().getNetwork().getId();
            if(networkId != null){
                notification.setInboxKeys(Set.of(networkId));
                notification.setBody(body.formatted(raspberryPi.getId(), raspberryPi.getCluster().getName()));
            }
        }
        catch (NullPointerException e){
            return;
        }
        entityNotificationService.save(notification);
    }*/
}
