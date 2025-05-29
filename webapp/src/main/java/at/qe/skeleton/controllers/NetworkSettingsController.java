package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.EcoModeSettingsDTO;
import at.qe.skeleton.dtos.NightModeSettingsDTO;
import at.qe.skeleton.dtos.TimedPlaybackDTO;
import at.qe.skeleton.services.NetworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for configuring various network feature settings
 * such as NightMode, TimedPlayback, and EcoMode for specific networks.
 */
@Tag(name = "Settings Controller")
@RestController
@RequestMapping("/api/network-settings")
public class NetworkSettingsController {

    private final NetworkService networkService;

    public NetworkSettingsController(NetworkService networkService) {
        this.networkService = networkService;
    }

    /**
     * Configure NightMode settings for a given Network.
     *
     * @param id the ID of the Network to configure NightMode for
     * @param nightModeSettingsDTO DTO containing start and end time for NightMode
     * @return HTTP 204 No Content if successful; HTTP 404 if network not found
     */
    @Operation(summary = "Configure NightMode settings", description = "Configure NightMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/night-mode/{id}")
    public ResponseEntity<Void> configureNightMode(
            @Parameter(name = "id", description = "The id of the Network to configure NightMode settings for.")
            @PathVariable Long id,
            @RequestBody NightModeSettingsDTO nightModeSettingsDTO) {
        networkService.configureNightMode(id, nightModeSettingsDTO.startTime(), nightModeSettingsDTO.endTime());
        return ResponseEntity.noContent().build();
    }

    /**
     * Configure TimedPlayback settings for a given Network.
     *
     * @param id the ID of the Network to configure TimedPlayback for
     * @param timedPlaybackDTO DTO containing the start time for TimedPlayback
     * @return HTTP 204 No Content if successful; HTTP 404 if network not found
     */
    @Operation(summary = "Configure TimedPlayback settings", description = "Configure TimedPlayback settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/timed-playback/{id}")
    public ResponseEntity<Void> configureTimedPlayback(
            @Parameter(name = "id", description = "The id of the cluster to configure TimedPlayback settings for.")
            @PathVariable Long id,
            @RequestBody TimedPlaybackDTO timedPlaybackDTO) {
        networkService.configureTimedPlayback(id, timedPlaybackDTO.startTime());
        return ResponseEntity.noContent().build();
    }

    /**
     * Configure EcoMode settings for a given Network.
     *
     * @param id the ID of the Network to configure EcoMode for
     * @param ecoModeSettingsDTO DTO containing the timeout value for EcoMode
     * @return HTTP 204 No Content if successful; HTTP 404 if network not found
     */
    @Operation(summary = "Configure EcoMode settings", description = "Configure EcoMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "Settings applied")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/eco-mode/{id}")
    public ResponseEntity<Void> configureEcoMode(
            @Parameter(name = "id", description = "The id of the cluster to configure EcoMode settings for.")
            @PathVariable Long id,
            @RequestBody EcoModeSettingsDTO ecoModeSettingsDTO) {
        networkService.configureEcoMode(id, ecoModeSettingsDTO.timeout());
        return ResponseEntity.noContent().build();
    }
}