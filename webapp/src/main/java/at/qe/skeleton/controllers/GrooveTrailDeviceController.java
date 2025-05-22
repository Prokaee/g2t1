package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.AccessControlOperation;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST Controller for managing Raspberry Pi devices in the GrooveTrail system.
 * Provides endpoints to retrieve device details, download songs,
 * fetch cluster and playlist information, manage rooms, and register devices.
 */
@RestController
@RequestMapping("/device/raspberry-pi")
public class GrooveTrailDeviceController {

    private final CommonService commonService;
    private final RaspberryPiMapper raspberryPiMapper;
    private final RaspberryPiService raspberryPiService;
    private final ClusterMapper clusterMapper;
    private final PlaylistMapper playlistMapper;
    private final RoomMapper roomMapper;

    @Autowired
    public GrooveTrailDeviceController(CommonService commonService, RaspberryPiMapper raspberryPiMapper,
                                       RaspberryPiService raspberryPiService, ClusterMapper clusterMapper,
                                       PlaylistMapper playlistMapper, RoomMapper roomMapper) {
        this.commonService = commonService;
        this.raspberryPiMapper = raspberryPiMapper;
        this.raspberryPiService = raspberryPiService;
        this.clusterMapper = clusterMapper;
        this.playlistMapper = playlistMapper;
        this.roomMapper = roomMapper;
    }

    /**
     * Retrieves details of a Raspberry Pi device by its generated ID.
     *
     * @param id the generated ID of the Raspberry Pi device
     * @return the RaspberryPiDTO containing device details
     */
    @GetMapping("/{id}")
    public ResponseEntity<RaspberryPiDTO> getRaspberryPiDetails(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        return ResponseEntity.ok(raspberryPiMapper.mapTo(raspberryPiService.findRaspberryPiByGeneratedId(id)));
    }

    /**
     * Downloads the audio file of a song by its ID.
     * If the song data is missing, returns a dummy placeholder.
     *
     * @param id the ID of the song to download
     * @return the song file as a downloadable resource
     */
    @GetMapping("/download/song/{id}")
    public ResponseEntity<InputStreamResource> download(@PathVariable("id") Long id) {
        Song song = commonService.loadSong(id, AccessControlOperation.LOAD_VIA_RASPBERRY);

        Path songPath = Paths.get(song.getSongDataPath());
        byte[] songData = null;
        if (!Files.exists(songPath)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (songPath.toFile().exists()) {
            try{
                songData = Files.readAllBytes(songPath);
            }
            catch (IOException exception){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }

        String filename = song.getTitle() + " - " + song.getArtist() + " - " + song.getSeconds() + ".mp3";
        /*
        byte[] songData = song.getSongData();

        if (songData == null) {
            //TODO: For Testing as we have no song data :/
            byte[] fakeSongData = "Hello World!".getBytes();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(fakeSongData.length)
                    .body(new InputStreamResource(new ByteArrayInputStream(fakeSongData)));
        }*/

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(songData.length)
                .body(new InputStreamResource(new ByteArrayInputStream(songData)));
    }

    /**
     * Retrieves the cluster details associated with a Raspberry Pi device.
     *
     * @param id the generated ID of the Raspberry Pi device
     * @return the ClusterDTO containing cluster details
     */
    @GetMapping("{id}/cluster")
    public ResponseEntity<ClusterDTO> getClusterDetails(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        return ResponseEntity.ok(clusterMapper.mapTo(commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY)));
    }

    /**
     * Retrieves the first playlist of the cluster associated with a Raspberry Pi device.
     *
     * @param id the generated ID of the Raspberry Pi device
     * @return the PlaylistDTO for playlist1
     */
    @GetMapping("/{id}/playlist1")
    public ResponseEntity<PlaylistDTO> getPlaylist1(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        Cluster cluster = commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY);
        return ResponseEntity.ok(playlistMapper.mapTo(cluster.getPlaylist1()));
    }

    /**
     * Retrieves the second playlist of the cluster associated with a Raspberry Pi device.
     *
     * @param id the generated ID of the Raspberry Pi device
     * @return the PlaylistDTO for playlist2
     */
    @GetMapping("/{id}/playlist2")
    public ResponseEntity<PlaylistDTO> getPlaylist2(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        Cluster cluster = commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY);
        return ResponseEntity.ok(playlistMapper.mapTo(cluster.getPlaylist2()));
    }

    /**
     * Retrieves the rooms associated with the cluster of a Raspberry Pi device.
     *
     * @param id the generated ID of the Raspberry Pi device
     * @return a set of RoomDTOs representing the rooms of the cluster
     */
    @GetMapping("/{id}/rooms")
    public ResponseEntity<Set<RoomDTO>> getRooms(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Cluster cluster = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster();
        if (cluster == null) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Set.of());
        }
        return ResponseEntity.ok(cluster.getRooms().stream().map(roomMapper::mapTo).collect(Collectors.toSet()));
    }

    /**
     * Registers a Raspberry Pi device by its generated ID and the remote IP address.
     *
     * @param id      the generated ID of the Raspberry Pi device
     * @param request the HttpServletRequest to obtain the remote IP address
     * @return the RaspberryPiDTO of the registered device
     */
    @PostMapping("/{id}/register")
    public ResponseEntity<RaspberryPiDTO> registerRaspberryPi(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .ok(raspberryPiMapper.mapTo(raspberryPiService.registerRaspberryPi(id, request.getRemoteAddr())));
    }

    /*@PatchMapping("/{id}/synchronized")
    public ResponseEntity<Void> confirmSynchronization(@PathVariable Long id) {
        raspberryPiService.confirmSynchronization(id);
        return ResponseEntity.noContent().build();
    }*/
}
