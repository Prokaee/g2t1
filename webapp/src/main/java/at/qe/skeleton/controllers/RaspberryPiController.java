package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.mappers.RaspberryPiCreateMapper;
import at.qe.skeleton.mappers.RaspberryPiMapper;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * REST Controller for managing RaspberryPi entities.
 * Provides endpoints to create, read, update, delete,
 * and synchronize RaspberryPis within the system.
 */
@Tag(name = "RaspberryPi Controller")
@RestController
@RequestMapping("/api/raspberryPi")
public class RaspberryPiController {

    private final RaspberryPiService raspberryPiService;
    private final RaspberryPiMapper raspberryPiMapper;
    private final CommonService commonService;
    private final RaspberryPiCreateMapper raspberryPiCreateMapper;;

    @Autowired
    public RaspberryPiController(RaspberryPiService raspberryPiService, RaspberryPiMapper raspberryPiMapper, CommonService commonService, RaspberryPiCreateMapper raspberryPiCreateMapper) {
        this.raspberryPiService = raspberryPiService;
        this.raspberryPiMapper = raspberryPiMapper;
        this.commonService = commonService;
        this.raspberryPiCreateMapper = raspberryPiCreateMapper;
    }

    /**
     * Retrieve all RaspberryPis in the system.
     *
     * @return A collection of RaspberryPiDTOs representing all RaspberryPis.
     * Returns HTTP 200 OK with the list, or HTTP 404 if none found.
     */
    @Operation(summary = "Get all RaspberryPis", description = "Fetch all RaspberryPis of the system")
    @ApiResponse(responseCode = "200", description = "Fetched all RaspberryPis successfully")
    @ApiResponse(responseCode = "404", description = "Found no RaspberryPis")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to fetch all RaspberryPis of the System")
    @GetMapping("")
    public ResponseEntity<Collection<RaspberryPiDTO>> getAllRaspberryPi() {
        return ResponseEntity.ok(raspberryPiService.findAll().stream().map(raspberryPiMapper::mapTo).toList());
    }

    /**
     * Retrieve all RaspberryPis belonging to a specific cluster.
     *
     * @param id The cluster's ID.
     * @return A collection of RaspberryPiDTOs in the specified cluster.
     * Returns HTTP 200 OK or HTTP 404 if no RaspberryPis found for the cluster.
     */
    @Operation(summary = "Get all RaspberryPis of a cluster", description = "Fetch all RaspberryPis of the cluster")
    @ApiResponse(responseCode = "200", description = "Fetched all RaspberryPis of the cluster successfully")
    @ApiResponse(responseCode = "404", description = "Found no RaspberryPis in the cluster")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access information of the given cluster")
    @GetMapping("/cluster/{id}")
    public ResponseEntity<Collection<RaspberryPiDTO>> getAllRaspberryPiByCluster(
            @Parameter(description = "Id of the cluster") @PathVariable Long id) {
        return ResponseEntity.ok(raspberryPiService.findByCluster(commonService.loadCluster(id)).stream().map(raspberryPiMapper::mapTo).toList());
    }

    /**
     * Get details of a specific RaspberryPi by its ID.
     *
     * @param id The RaspberryPi ID.
     * @return The RaspberryPiDTO for the given ID.
     * Returns HTTP 200 OK or HTTP 404 if RaspberryPi not found.
     */
    @Operation(summary = "Get a RaspberryPi", description = "Get a specific RaspberryPi by id")
    @ApiResponse(responseCode = "200", description = "Fetched RaspberryPi successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access information about this Raspberrypi")
    @GetMapping("/{id}")
    public ResponseEntity<RaspberryPiDTO> getRaspberryPi(
            @Parameter(description = "id of the raspberryPi") @PathVariable Long id
    ){
        return ResponseEntity.ok(raspberryPiMapper.mapTo(commonService.loadRaspberryPi(id)));
    }

    /**
     * Get all visible RaspberryPis accessible to the current User.
     *
     * @return A collection of RaspberryPiDTOs representing the visible RaspberryPis.
     * Returns HTTP 200 OK with the list.
     */
    @Operation(summary = "Get all visible RaspberryPis", description = "Get all visible RaspberryPis for a User")
    @ApiResponse(responseCode = "200", description = "Fetched all RaspberryPis of the User successfully")
    @GetMapping("/visible")
    public ResponseEntity<Collection<RaspberryPiDTO>> getVisibleSensorStations(){
        return ResponseEntity.ok(raspberryPiService.getAllVisibleRaspberryPis().stream().map(raspberryPiMapper::mapTo).toList());
    }

    /**
     * Update an existing RaspberryPi with the provided data.
     *
     * @param id The ID of the RaspberryPi to update.
     * @param raspberryPiDTO The data to update the RaspberryPi with.
     * @return The updated RaspberryPiDTO.
     * Returns HTTP 200 OK on success or HTTP 404 if RaspberryPi not found.
     */
    @Operation(summary = "Update a RaspberryPi", description = "Update a specific RaspberryPi with a given RaspberryPiDTO")
    @ApiResponse(responseCode = "200", description = "Updated the RaspberryPi successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "400", description = "The given RaspberryPiDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The updated RaspberryPi violates one or more constraints")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to update the given RaspberryPi")
    @PatchMapping("/{id}")
    public ResponseEntity<RaspberryPiDTO> updateRaspberryPi(
            @Parameter(description = "Id of the RaspberryPi") @PathVariable Long id,
            @Valid @RequestBody RaspberryPiDTO raspberryPiDTO
    ){
        return ResponseEntity.ok(raspberryPiMapper.mapTo(raspberryPiService.saveRaspberryPi(raspberryPiMapper.mapFrom(raspberryPiDTO))));
    }

    /**
     * Create a new RaspberryPi based on the provided creation data.
     *
     * @param raspberryPiCreateDTO DTO containing the necessary data to create a RaspberryPi.
     * @return The created RaspberryPiDTO.
     * Returns HTTP 200 OK if successful,
     * HTTP 400 Bad Request if the DTO is invalid,
     * or HTTP 409 Conflict if constraints are violated.
     */
    @Operation(summary = "Create a RaspberryPi", description = "Create a RaspberryPi with a given RaspberryPiCreateDTO")
    @ApiResponse(responseCode = "200", description = "The RaspberryPi was created successfully")
    @ApiResponse(responseCode = "400", description = "The given RaspberryPiCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created RaspberryPi violates one or more constraints")
    @PostMapping("")
    public ResponseEntity<RaspberryPiDTO> createRaspberryPi(
            @Valid @RequestBody RaspberryPiCreateDTO raspberryPiCreateDTO
    ){
        return ResponseEntity.ok(raspberryPiMapper.mapTo(raspberryPiService.saveRaspberryPi(raspberryPiCreateMapper.mapFrom(raspberryPiCreateDTO))));
    }

    /**
     * Delete a RaspberryPi identified by its ID.
     *
     * @param id The ID of the RaspberryPi to delete.
     * @return HTTP 200 OK if deletion succeeded,
     * HTTP 404 Not Found if no RaspberryPi exists for the given ID,
     * HTTP 409 Conflict if the RaspberryPi could not be deleted,
     * or HTTP 403 Forbidden if the user lacks permission.
     */
    @Operation(summary = "Delete a raspberryPi", description = "Delete a specific RaspberryPi by id")
    @ApiResponse(responseCode = "200", description = "The RaspberryPi was deleted successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "409", description = "The given RaspberryPi could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete this RaspberryPi")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRaspberryPi(
            @Parameter(description = "id of the RaspberryPi") @PathVariable Long id
    ){
        raspberryPiService.deleteRaspberryPi(commonService.loadRaspberryPi(id));
        return ResponseEntity.ok().build();
    }

    /**
     * Initiate synchronization of a RaspberryPi by its ID.
     *
     * @param id The ID of the RaspberryPi to synchronize.
     * @return HTTP 200 OK if synchronization started successfully,
     * HTTP 403 Forbidden if the user is unauthorized,
     * or HTTP 404 Not Found if no RaspberryPi exists for the given ID.
     */
    @Operation(summary = "Synchronize a raspberryPi.", description = "Attempt to Synchronize RaspberryPi by Id.")
    @ApiResponse(responseCode = "200", description = "Synchronization was started successfully.")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access this RaspberryPi.")
    @ApiResponse(responseCode = "404", description = "For the given Id no RaspberryPI was found.")
    @PatchMapping("/{id}/synchronize")
    public ResponseEntity<Void> synchronizeRaspberryPi(@Parameter(description = "GeneratedId of the RaspberryPi") @PathVariable Long id){
        raspberryPiService.synchronizeRaspberryPi(id);
        return ResponseEntity.ok().build();
    }
}
