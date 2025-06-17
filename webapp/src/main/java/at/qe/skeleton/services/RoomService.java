package at.qe.skeleton.services;

import at.qe.skeleton.dtos.NightModeStateWebappDTO;
import at.qe.skeleton.exceptions.CouldNotConnectToRaspberryPiException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.monitors.logger.ExceptionLogger;
import at.qe.skeleton.monitors.updaters.WebappUpdater;
import at.qe.skeleton.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * Service class for managing Room entities including CRUD operations,
 * retrieval by cluster, visibility filtering, and handling of night mode state.
 */
@Service
public class RoomService{

    private final RoomRepository roomRepository;

    private final BuildingRepository buildingRepository;

    private final ClusterRepository clusterRepository;

    private final CommonService commonService;
    private final WebappUpdater webappUpdater;
    private final ExceptionLogger exceptionLogger;

    @Autowired
    public RoomService(RoomRepository roomRepository, BuildingRepository buildingRepository, ClusterRepository clusterRepository, CommonService commonService, WebappUpdater webappUpdater, ExceptionLogger exceptionLogger) {
        this.roomRepository = roomRepository;
        this.buildingRepository = buildingRepository;
        this.clusterRepository = clusterRepository;
        this.commonService = commonService;
        this.webappUpdater = webappUpdater;
        this.exceptionLogger = exceptionLogger;
    }

    /**
     * Retrieves all rooms.
     * Requires SYSTEM_ADMIN authority.
     *
     * @return a collection of all rooms
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Collection<Room> findAll() {
        return roomRepository.findAll();
    }

    /**
     * Retrieves all rooms belonging to a cluster by the cluster's id.
     *
     * @param clusterId the id of the cluster
     * @return a set of rooms in the cluster
     */
    public Set<Room> getRoomsByCluster(Long clusterId) {
        Cluster cluster = commonService.loadCluster(clusterId);
        return cluster.getRooms();
    }

    /**
     * Retrieves all rooms that the current user is authorized to view.
     *
     * @return a set of visible rooms
     */
    public Set<Room> getAllVisibleRooms() {
        Set<Room> visibleRooms = new HashSet<>();
        Set<Room> allRooms = new HashSet<>(roomRepository.findAll());
        allRooms.forEach(room -> {
            try{
                commonService.loadRoom(room.getId());
                visibleRooms.add(room);
            }
            catch (SecurityException ignored){}
        });
        return visibleRooms;
    }

    /**
     * Saves a room entity. If the room is new, it authorizes creation;
     * otherwise, updates the existing room, including its cluster, building,
     * speakers, and sensor stations associations.
     *
     * @param room the room entity to save
     * @return the saved room entity
     */
    public Room saveRoom(Room room) {
        Room original;
        Cluster cluster = null;
        if(room.getCluster() != null){
            cluster = commonService.loadCluster(room.getCluster().getId());
        }
        Building building = commonService.loadBuilding(room.getBuilding().getId());
        if(!room.isNew()) {
            original = commonService.loadRoom(room.getId(),AccessControlOperation.UPDATE);

            Cluster originalCluster = original.getCluster();
            if(originalCluster != null){
                originalCluster.getRooms().remove(original);
                clusterRepository.save(originalCluster);
            }

            Building originalBuilding = original.getBuilding();
            originalBuilding.getRooms().remove(original);
            buildingRepository.save(originalBuilding);

            original.setName(room.getName());

            original.setBuilding(room.getBuilding());

            original.setCluster(room.getCluster());

            Set<Speaker> removedSpeakers = new HashSet<>(original.getSpeakers());
            removedSpeakers.removeAll(room.getSpeakers());
            original.getSpeakers().removeAll(removedSpeakers);
            original.getSpeakers().addAll(room.getSpeakers());

            Set<SensorStation> removedSensorStations = new HashSet<>(original.getSensorStations());
            removedSensorStations.removeAll(room.getSensorStations());
            original.getSensorStations().removeAll(removedSensorStations);
            original.getSensorStations().addAll(room.getSensorStations());
        }
        else{
            original = room;
            commonService.authorizeCreateOperation(original);
        }
        if(cluster != null){
            cluster.getRooms().add(original);
        }

        building.getRooms().add(original);
        Collection<Speaker> speakers = new ArrayList<>(original.getSpeakers());
        Collection<SensorStation> sensorStations = new ArrayList<>(original.getSensorStations());
        speakers.forEach(speaker -> {
            speaker.setRoom(original);
        });
        sensorStations.forEach(sensorStation -> {
            sensorStation.setRoom(original);
        });
        roomRepository.save(original);
        if(cluster != null){
            clusterRepository.save(cluster);
        }
        buildingRepository.save(building);

        return original;
    }

    /**
     * Deletes a room by its id, removing it from associated cluster and building first.
     *
     * @param id the id of the room to delete
     */
    private void deleteRoom(Long id){
        Room room = commonService.loadRoom(id, AccessControlOperation.DELETE);
        Cluster cluster = null;
        if(room.getCluster() != null){
            cluster = commonService.loadCluster(room.getCluster().getId());
            cluster.getRooms().remove(room);
        }
        Building building = commonService.loadBuilding(room.getBuilding().getId());
        building.getRooms().remove(room);
        roomRepository.delete(room);
        if(cluster != null){
            clusterRepository.save(cluster);
        }
        buildingRepository.save(building);
    }

    /**
     * Deletes a room.
     *
     * @param room the room to delete
     */
    public void deleteRoom(Room room){
        deleteRoom(room.getId());
    }

    /**
     * Retrieves the night mode state for a given room by id.
     * If connection to Raspberry Pi fails, logs the exception and throws
     * a CouldNotConnectToRaspberryPiException.
     *
     * @param id the id of the room
     * @return the night mode state DTO
     * @throws CouldNotConnectToRaspberryPiException if unable to connect to Raspberry Pi
     */
    public NightModeStateWebappDTO getNightModeState(Long id){
        Room room = commonService.loadRoom(id);
        try{
            return webappUpdater.handleNightModeRequest(room).get();
        }
        catch (ExecutionException | InterruptedException e) {
            Thread.currentThread().interrupt();
            Throwable cause = e.getCause();
            exceptionLogger.logException("NightModeRequest", String.format("%s, %s", id, "get Night Mode"), cause);
            throw new CouldNotConnectToRaspberryPiException("Could not connect to raspberryPies of room " + room.getName());
        }
    }
}


