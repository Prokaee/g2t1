package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.dtos.NetworkDTO;
import at.qe.skeleton.mappers.NetworkCreateMapper;
import at.qe.skeleton.mappers.NetworkMapper;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import at.qe.skeleton.services.UserxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * REST Controller for managing network resources.
 * Provides endpoints to get, create, update, and delete networks,
 * as well as activate/deactivate network features like EcoMode, TimedPlayback, and NightMode.
 */
@Tag(name = "Network Controller")
@RestController
@RequestMapping("/api/network")
public class NetworkController {

    private final UserxService userxService;
    private final NetworkMapper networkMapper;
    private final NetworkService networkService;
    private final NetworkCreateMapper networkCreateMapper;
    private final CommonService commonService;


    public NetworkController(UserxService userxService, NetworkMapper networkMapper, NetworkService networkService, NetworkCreateMapper networkCreateMapper, CommonService commonService) {
        this.userxService = userxService;
        this.networkMapper = networkMapper;
        this.networkService = networkService;
        this.networkCreateMapper = networkCreateMapper;
        this.commonService = commonService;
    }

    /**
     * Get all networks associated with a specific user.
     * @param id the user ID
     * @return a collection of NetworkDTO objects belonging to the user
     * @throws EntityNotFoundException if the user is not found
     */
    @Operation(summary = "Get all Networks by User", description = "Get all Networks by User id.")
    @ApiResponse(responseCode = "200", description = "Networks returned.")
    @ApiResponse(responseCode = "404", description = "No User found.")
    @GetMapping("/user/{id}")
    public ResponseEntity<Collection<NetworkDTO>> getNetworksByUser(
            @Parameter(name = "id", description = "The id of the User to get Networks from.")
            @PathVariable Long id) {
        Userx user = userxService.loadUser(id).orElseThrow(() -> new EntityNotFoundException("user with id " + id + " not found"));
        return ResponseEntity
                .ok(user.getNetworks().stream()
                        .map(networkMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    /**
     * Get all existing networks.
     * @return a collection of all NetworkDTO objects
     */
    @Operation(summary = "Get all Networks", description = "Get all existing Networks.")
    @ApiResponse(responseCode = "200", description = "Networks returned.")
    @ApiResponse(responseCode = "404", description = "No Users found.")
    @GetMapping("")
    public ResponseEntity<Collection<NetworkDTO>> getNetworks() {
        return ResponseEntity
                .ok(networkService.getAllNetworks().stream()
                        .map(networkMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    /**
     * Get all networks where the currently logged-in user is a member.
     * @return a collection of NetworkDTO objects
     */
    @Operation(summary = "Get all Networks for a user", description = "Get all Networks that contain the current user.")
    @ApiResponse(responseCode = "200", description = "Networks returned.")
    @GetMapping("/member")
    public ResponseEntity<Collection<NetworkDTO>> getNetworksOfUser(){
        return ResponseEntity.ok(networkService.getAllNetworksOfUser().stream().map(networkMapper::mapTo).toList());
    }

    /**
     * Get a network by its ID.
     * @param id the network ID
     * @return the NetworkDTO object for the given ID
     * @throws EntityNotFoundException if the network is not found
     */
    @Operation(summary = "Get a Network", description = "Get an existing Network.")
    @ApiResponse(responseCode = "200", description = "Network returned.")
    @ApiResponse(responseCode = "404", description = "No Network found.")
    @GetMapping("/{id}")
    public ResponseEntity<NetworkDTO> getNetwork(
            @Parameter(name = "id", description = "The id of the network to get.") @PathVariable Long id) {
        return ResponseEntity
                .ok(networkMapper.mapTo(commonService.loadNetwork(id)));
    }

    /**
     * Create a new network.
     * @param networkDTO the data for the new network
     * @return the created NetworkDTO object
     */
    @Operation(summary = "Create a Network", description = "Create a new Network.")
    @ApiResponse(responseCode = "201", description = "Network created.")
    @ApiResponse(responseCode = "404", description = "No Networks found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("")
    public ResponseEntity<NetworkDTO> createNetwork(@RequestBody NetworkCreateDTO networkDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(networkMapper.mapTo(networkService.saveNetwork(networkCreateMapper.mapFrom(networkDTO))));
    }

    /**
     * Update an existing network by ID.
     * @param id the ID of the network to update
     * @param networkDTO the updated network data
     * @return the updated NetworkDTO object
     * @throws IllegalArgumentException if the ID in path and DTO don't match
     */
    @Operation(summary = "Update a Network", description = "Update a Network by id.")
    @ApiResponse(responseCode = "200", description = "Network updated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PatchMapping("/{id}")
    public ResponseEntity<NetworkDTO> updateNetwork(
            @Parameter(name = "id", description = "Network updated.")
            @PathVariable Long id,
            @RequestBody NetworkDTO networkDTO) {
        if (!id.equals(networkDTO.id())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity
                .ok(networkMapper.mapTo(networkService.saveNetwork(networkMapper.mapFrom(networkDTO))));
    }

    /**
     * Delete a network by ID.
     * @param id the ID of the network to delete
     */
    @Operation(summary = "Delete a Network", description = "Delete a Network by id.")
    @ApiResponse(responseCode = "204", description = "Network deleted.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNetwork(
            @Parameter(name = "id", description = "Network deleted.")
            @PathVariable Long id) {
        networkService.deleteNetwork(commonService.loadNetwork(id));
        return ResponseEntity.noContent().build();
    }

    /**
     * Delete a network by ID.
     * @param id the ID of the network to delete
     */
    @Operation(summary = "Activate EcoMode settings", description = "Activate EcoMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/eco-mode/activate/{id}")
    public ResponseEntity<Void> activateEcoMode(
            @Parameter(name = "id", description = "The id of the network to activate EcoMode for.")
            @PathVariable Long id) {
        networkService.activateEcoMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivate EcoMode for the given network ID.
     * @param id the network ID
     */
    @Operation(summary = "Deactivate EcoMode settings", description = "Deactivate EcoMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/eco-mode/deactivate/{id}")
    public ResponseEntity<Void> deactivateEcoMode(
            @Parameter(name = "id", description = "The id of the network to deactivate EcoMode for.")
            @PathVariable Long id) {
        networkService.deactivateEcoMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Activate TimedPlayback for the given network ID.
     * @param id the network ID
     */
    @Operation(summary = "Activate TimedPlayback settings", description = "Activate TimedPlayback settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/timed-playback/activate/{id}")
    public ResponseEntity<Void> activateTimedPlayback(
            @Parameter(name = "id", description = "The id of the network to activate TimedPlayback for.")
            @PathVariable Long id) {
        networkService.activateTimedPlayback(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivate TimedPlayback for the given network ID.
     * @param id the network ID
     */
    @Operation(summary = "Deactivate TimedPlayback settings", description = "Deactivate TimedPlayback settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/timed-playback/deactivate/{id}")
    public ResponseEntity<Void> deactivateTimedPlayback(
            @Parameter(name = "id", description = "The id of the network to deactivate TimedPlayback for.")
            @PathVariable Long id) {
        networkService.deactivateTimedPlayback(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Activate NightMode for the given network ID.
     * @param id the network ID
     */
    @Operation(summary = "Activate NightMode settings", description = "Activate NightMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/night-mode/activate/{id}")
    public ResponseEntity<Void> activateNightMode(
            @Parameter(name = "id", description = "The id of the network to activate NightMode for.")
            @PathVariable Long id) {
        networkService.activateNightMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivate NightMode for the given network ID.
     * @param id the network ID
     */
    @Operation(summary = "Deactivate NightMode settings", description = "Deactivate NightMode settings for Network by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/night-mode/deactivate/{id}")
    public ResponseEntity<Void> deactivateNightMode(
            @Parameter(name = "id", description = "The id of the network to deactivate NightMode for.")
            @PathVariable Long id) {
        networkService.deactivateNightMode(id);
        return ResponseEntity.noContent().build();
    }
}
