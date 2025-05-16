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
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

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

    @GetMapping("/{id}")
    public ResponseEntity<RaspberryPiDTO> getRaspberryPiDetails(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        return ResponseEntity.ok(raspberryPiMapper.mapTo(raspberryPiService.findRaspberryPiByGeneratedId(id)));
    }

    @GetMapping("/download/song/{id}")
    public ResponseEntity<InputStreamResource> download(@PathVariable("id") Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Song song = commonService.loadSong(id, AccessControlOperation.LOAD_VIA_RASPBERRY);

        byte[] songData = song.getSongData();
        String filename = song.getTitle() + " - " + song.getArtist() + " - " + song.getSeconds() + ".mp3";

        if (songData == null) {
            //TODO: For Testing as we have no song data :/
            byte[] fakeSongData = "Hello World!".getBytes();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(fakeSongData.length)
                    .body(new InputStreamResource(new ByteArrayInputStream(fakeSongData)));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(songData.length)
                .body(new InputStreamResource(new ByteArrayInputStream(songData)));
    }

    @GetMapping("{id}/cluster")
    public ResponseEntity<ClusterDTO> getClusterDetails(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        return ResponseEntity.ok(clusterMapper.mapTo(commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY)));
    }

    @GetMapping("/{id}/playlist1")
    public ResponseEntity<PlaylistDTO> getPlaylist1(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        Cluster cluster = commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY);
        return ResponseEntity.ok(playlistMapper.mapTo(cluster.getPlaylist1()));
    }

    @GetMapping("/{id}/playlist2")
    public ResponseEntity<PlaylistDTO> getPlaylist2(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Long clusterId = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster().getId();
        Cluster cluster = commonService.loadCluster(clusterId, AccessControlOperation.LOAD_VIA_RASPBERRY);
        return ResponseEntity.ok(playlistMapper.mapTo(cluster.getPlaylist2()));
    }

    @GetMapping("/{id}/rooms")
    public ResponseEntity<Set<RoomDTO>> getRooms(@PathVariable Long id) {
        raspberryPiService.loginRaspberryPi(id);
        Cluster cluster = raspberryPiService.findRaspberryPiByGeneratedId(id).getCluster();
        if (cluster == null) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Set.of());
        }
        return ResponseEntity.ok(cluster.getRooms().stream().map(roomMapper::mapTo).collect(Collectors.toSet()));
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<RaspberryPiDTO> registerRaspberryPi(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .ok(raspberryPiMapper.mapTo(raspberryPiService.registerRaspberryPi(id, request.getRemoteAddr())));
    }

    @PatchMapping("/{id}/synchronized")
    public ResponseEntity<Void> confirmSynchronization(@PathVariable Long id) {
        raspberryPiService.confirmSynchronization(id);
        return ResponseEntity.noContent().build();
    }
}
