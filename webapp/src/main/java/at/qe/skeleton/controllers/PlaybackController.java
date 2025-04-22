package at.qe.skeleton.controllers;

import at.qe.skeleton.services.PlaybackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Playback Controller")
@RestController
@RequestMapping("/api/playback")
public class PlaybackController {
    private final PlaybackService playbackService;

    @Autowired
    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    @Operation(summary = "Start Playback", description = "Start Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback started.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/start/{id}")
    public ResponseEntity<List<String>> startPlayback(@Parameter(description = "The id of the Cluster to start Playback in.") @PathVariable Long id) {
        List<String> response = playbackService.startPlayback(id);
        if (response.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Operation(summary = "Stop Playback", description = "Stop Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback stopped.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/stop")
    public ResponseEntity<List<String>> stopPlayback(@Parameter(description = "The id of the Cluster to stop Playback in.") @RequestParam Long id) {
        List<String> response = playbackService.stopPlayback(id);
        if (response.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Operation(summary = "Skip Playback", description = "Skip Playback in Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Playback skipped.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/skip")
    public ResponseEntity<List<String>> skipPlayback(@Parameter(description = "The id of the Cluster to skip Playback in.") @RequestParam Long id) {
        List<String> response = playbackService.skipPlayback(id);
        if (response.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}