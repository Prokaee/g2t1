package at.qe.skeleton.controllers;

import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaybackAction;
import at.qe.skeleton.services.PlaybackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Playback Controller")
@RestController
@RequestMapping("/api/playback")
public class PlaybackController {
    private final PlaybackService playbackService;

    private final ClusterService clusterService;
    private final CommonService commonService;

    @Autowired
    public PlaybackController(PlaybackService playbackService, ClusterService clusterService, CommonService commonService) {
        this.playbackService = playbackService;
        this.clusterService = clusterService;
        this.commonService = commonService;
    }

    @Operation(summary = "Start Playback of Default Playlist", description = "Start Playback of Default Playlist in Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Playback started.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/start-default/{id}")
    public ResponseEntity<Map<Long, String>> startPlaybackDefault(@Parameter(description = "The id of the Cluster to start Playback in.") @PathVariable Long id) {
        Map<Long, String> response = playbackService.startPlaybackDefault(id);
        updateCluster(response, id, PlaybackAction.START_DEFAULT);
        return buildResponse(response);
    }

    @Operation(summary = "Start Playback of Alternative Playlist", description = "Start Playback of Alternative Playlist in Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Playback started.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/start-alternative/{id}")
    public ResponseEntity<Map<Long, String>> startPlaybackAlternative(@Parameter(description = "The id of the Cluster to start Playback in.") @PathVariable Long id) {
        Map<Long, String> response = playbackService.startPlaybackAlternative(id);
        updateCluster(response, id, PlaybackAction.START_ALTERNATIVE);
        return buildResponse(response);
    }

    @Operation(summary = "Stop Playback", description = "Stop Playback in Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Playback stopped.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/stop/{id}")
    public ResponseEntity<Map<Long, String>> stopPlayback(@Parameter(description = "The id of the Cluster to stop Playback in.") @PathVariable Long id) {
        Map<Long, String> response = playbackService.stopPlayback(id);
        updateCluster(response, id, PlaybackAction.STOP);
        return buildResponse(response);
    }

    @Operation(summary = "Skip Playback", description = "Skip Playback in Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Playback skipped.")
    @ApiResponse(responseCode = "207", description = "Playback skipped on some RaspberryPis. The others failed.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/skip/{id}")
    public ResponseEntity<Map<Long, String>> skipPlayback(@Parameter(description = "The id of the Cluster to skip Playback in.") @PathVariable Long id) {
        Map<Long, String> response = playbackService.skipPlayback(id);
        updateCluster(response, id, PlaybackAction.SKIP);
        ResponseEntity<Map<Long, String>> responseEntity = buildResponse(response);
        return responseEntity;
    }

    public ResponseEntity<Map<Long, String>> buildResponse(Map<Long, String> response) {
        if (response == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        Map<Long, String> generatedIdResponse = new HashMap<>();
        for(Map.Entry<Long, String> entry : response.entrySet()) {
            Long generatedId = commonService.loadRaspberryPi(entry.getKey()).getGenerateId();
            generatedIdResponse.put(generatedId, entry.getValue());
        }
        for (Map.Entry<Long, String> entry : response.entrySet()) {
            if (entry.getValue() == null || !entry.getValue().startsWith("2")) {
                return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(generatedIdResponse);
            }
        }
        return ResponseEntity.ok(generatedIdResponse);
    }

    private void updateCluster(Map<Long, String> response, Long clusterId, PlaybackAction action) {
        for(Map.Entry<Long, String> entry : response.entrySet()) {
            if(entry.getValue() != null && entry.getValue().startsWith("2")) { //at least one raspberry got updated successfully
                clusterService.adjustClusterTowardsPlayback(clusterId, action);
                return;
            }
        }
    }
}
