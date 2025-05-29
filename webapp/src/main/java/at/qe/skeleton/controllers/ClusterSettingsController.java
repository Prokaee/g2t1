package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.EcoModeSettingsDTO;
import at.qe.skeleton.dtos.NightModeSettingsDTO;
import at.qe.skeleton.dtos.TimedPlaybackDTO;
import at.qe.skeleton.services.ClusterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for managing ClusterSettings.
 * Provides endpoints to configure EcoMode, TimedPlayback and NightMode
 */
@Tag(name = "Settings Controller")
@RestController
@RequestMapping("/api/cluster-settings")
public class ClusterSettingsController {

    private final ClusterService clusterService;

    @Autowired
    public ClusterSettingsController(ClusterService clusterService) {
        this.clusterService = clusterService;
    }

    /**
     * Configures NightMode settings for a specific cluster.
     *
     * @param id                    the ID of the cluster to configure
     * @param nightModeSettingsDTO the DTO containing start and end time for NightMode
     * @return HTTP 204 if successful, or 404 if the cluster was not found
     */
    @Operation(summary = "Configure NightMode settings", description = "Configure NightMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/night-mode/{id}")
    public ResponseEntity<Void> configureNightMode(
            @Parameter(name = "id", description = "The id of the cluster to configure NightMode settings for.")
            @PathVariable Long id,
            @RequestBody NightModeSettingsDTO nightModeSettingsDTO) {
        clusterService.configureNightMode(id, nightModeSettingsDTO.startTime(), nightModeSettingsDTO.endTime());
        return ResponseEntity.noContent().build();
    }

    /**
     * Configures TimedPlayback settings for a specific cluster.
     *
     * @param id                 the ID of the cluster to configure
     * @param timedPlaybackDTO  the DTO containing the start time for TimedPlayback
     * @return HTTP 204 if successful, or 404 if the cluster was not found
     */
    @Operation(summary = "Configure TimedPlayback settings", description = "Configure TimedPlayback settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/timed-playback/{id}")
    public ResponseEntity<Void> configureTimedPlayback(
            @Parameter(name = "id", description = "The id of the cluster to configure TimedPlayback settings for.")
            @PathVariable Long id,
            @RequestBody TimedPlaybackDTO timedPlaybackDTO) {
        clusterService.configureTimedPlayback(id, timedPlaybackDTO.startTime());
        return ResponseEntity.noContent().build();
    }

    /**
     * Configures EcoMode settings for a specific cluster.
     *
     * @param id                the ID of the cluster to configure
     * @param ecoModeSettingsDTO the DTO containing the timeout setting for EcoMode
     * @return HTTP 204 if successful, or 404 if the cluster was not found
     */
    @Operation(summary = "Configure EcoMode settings", description = "Configure EcoMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/eco-mode/{id}")
    public ResponseEntity<Void> configureEcoMode(
            @Parameter(name = "id", description = "The id of the cluster to configure EcoMode settings for.")
            @PathVariable Long id,
            @RequestBody EcoModeSettingsDTO ecoModeSettingsDTO
    ) {
        clusterService.configureEcoMode(id, ecoModeSettingsDTO.timeout());
        return ResponseEntity.noContent().build();
    }
}