package at.qe.skeleton.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Playback Controller")
@RestController
@RequestMapping("/api/playback")
public class PlaybackController {

    @Operation(summary = "Start Playback", description = "Start Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback started.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/start")
    public ResponseEntity<Void> startPlayback(@Parameter(description = "The id of the Cluster to start Playback in.") @RequestParam String id) {
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Stop Playback", description = "Stop Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback stopped.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/stop")
    public ResponseEntity<Void> stopPlayback(@Parameter(description = "The id of the Cluster to stop Playback in.") @RequestParam String id) {
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Skip Playback", description = "Skip Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback skipped.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/skip")
    public ResponseEntity<Void> skipPlayback(@Parameter(description = "The id of the Cluster to skip Playback in.") @RequestParam String id) {
        return ResponseEntity.noContent().build();
    }
}