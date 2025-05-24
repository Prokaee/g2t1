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

/**
 * Service class for managing RaspberryPi entities, including operations
 * such as retrieval, creation, update, deletion, registration, login,
 * and synchronization within clusters.
 */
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

    /**
     * Retrieves all RaspberryPi entities.
     * @return a collection of all RaspberryPi entities
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<RaspberryPi> findAll() {
        return raspberryPiRepository.findAll();
    }

    /**
     * Retrieves all RaspberryPis belonging to a specific cluster.
     *
     * @param cluster the cluster whose RaspberryPis to retrieve
     * @return a set of RaspberryPis in the cluster
     */
    public Set<RaspberryPi> findByCluster(Cluster cluster) {
        return cluster.getRaspberryPis();
    }

    /**
     * Retrieves all RaspberryPis that the current user is authorized to see.
     *
     * @return a set of visible RaspberryPis
     */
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

    /**
     * Saves a RaspberryPi entity, handling both creation and update operations.
     * Updates cluster associations accordingly.
     *
     * @param raspberryPi the RaspberryPi entity to save
     * @return the saved RaspberryPi entity
     */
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

    /**
     * Deletes a RaspberryPi entity by its id, removing it from its cluster first.
     *
     * @param id the id of the RaspberryPi to delete
     */
    private void deleteRaspberryPi(Long id) {
        RaspberryPi raspberryPi = commonService.loadRaspberryPi(id, AccessControlOperation.DELETE);
        Cluster cluster = commonService.loadCluster(raspberryPi.getCluster().getId());
        cluster.getRaspberryPis().remove(raspberryPi);
        raspberryPiRepository.delete(raspberryPi);
        clusterRepository.save(cluster);
    }

    /**
     * Deletes a RaspberryPi entity.
     *
     * @param raspberryPi the RaspberryPi to delete
     */
    public void deleteRaspberryPi(RaspberryPi raspberryPi) {
        deleteRaspberryPi(raspberryPi.getId());
    }

    /**
     * Finds a RaspberryPi by its generated identifier.
     *
     * @param generatedId the generated id of the RaspberryPi
     * @return the found RaspberryPi
     * @throws IllegalArgumentException if generatedId is null
     * @throws EntityNotFoundException if no RaspberryPi is found with the given generatedId
     */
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

    /**
     * Grants artificial SYSTEM_ADMIN permissions for the given generatedId.
     *
     * @param generatedId the generated id used as authentication principal
     */
    private void grantArtificialPermissions(Long generatedId) {
        Set<UserxRole> authorities = Set.of(UserxRole.SYSTEM_ADMIN);
        Authentication authentication = new UsernamePasswordAuthenticationToken(generatedId.toString(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * Registers a RaspberryPi with its generated id and IP address.
     * Grants artificial permissions and updates IP mappings.
     *
     * @param generatedId the generated id of the RaspberryPi
     * @param ip the IP address of the RaspberryPi
     * @return the registered RaspberryPi
     */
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

    /**
     * Logs in a RaspberryPi by its generated id, granting artificial permissions.
     *
     * @param generatedId the generated id of the RaspberryPi
     */
    public void loginRaspberryPi(Long generatedId) {
        findRaspberryPiByGeneratedId(generatedId);
        grantArtificialPermissions(generatedId);
    }

    /**
     * Synchronizes the RaspberryPi with the given id by triggering the updater.
     *
     * @param id the generated id of the RaspberryPi to synchronize
     */
    public void synchronizeRaspberryPi(Long id){
        RaspberryPi raspberryPi = findRaspberryPiByGeneratedId(id);
        commonService.loadRaspberryPi(raspberryPi.getId());
        raspberryPiUpdater.handleSingleNotificationRequest(raspberryPi, "raspberry-pi", commonService.getAuthenticatedUser().getId());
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
