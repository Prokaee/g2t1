package at.qe.skeleton.controllers;


import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.mappers.BuildingCreateMapper;
import at.qe.skeleton.mappers.BuildingMapper;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * Controller class for managing buildings.
 * Provides REST API endpoints to create, read, update, and delete buildings,
 * as well as to query all buildings or only visible buildings.
 */
@Tag(name = "Building Controller")
@RestController
@RequestMapping("/api/building")
public class BuildingController {

    private final BuildingService buildingService;

    private final BuildingMapper buildingMapper;

    private final BuildingCreateMapper buildingCreateMapper;

    private final CommonService commonService;

    @Autowired
    public BuildingController(BuildingService buildingService, BuildingMapper buildingMapper, BuildingCreateMapper buildingCreateMapper, CommonService commonService) {
        this.buildingService = buildingService;
        this.buildingMapper = buildingMapper;
        this.buildingCreateMapper = buildingCreateMapper;
        this.commonService = commonService;
    }

    /**
     * Retrieves all buildings.
     *
     * @return ResponseEntity containing a collection of BuildingDTO representing all buildings, with HTTP status 200 OK
     */
    @Operation(summary = "Get all Buildings", description = "Query all existing Buildings")
    @ApiResponse(responseCode = "200", description = "All Buildings returned")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to fetch all buildings of the system")
    @GetMapping("")
    public ResponseEntity<Collection<BuildingDTO>> getAllBuildings() {
        return ResponseEntity.ok(buildingService.findAll().stream().map(buildingMapper::mapTo).toList());
    }

    /**
     * Retrieves a building by its ID.
     *
     * @param id The ID of the building to retrieve
     * @return ResponseEntity with the BuildingDTO if found (HTTP 200), or HTTP 404 if not found
     */
    @Operation(summary = "Get a building by it's id", description = "Query a building by it's id")
    @ApiResponse(responseCode = "200", description = "Found a building with the given id")
    @ApiResponse(responseCode = "404", description = "There exists no building with the given id")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to fetch this building")
    @GetMapping("/{id}")
    public ResponseEntity<BuildingDTO> getBuilding(
            @Parameter(name = "id", description = "The id of the building to get")
            @PathVariable Long id) {
        return ResponseEntity.ok(buildingMapper.mapTo(commonService.loadBuilding(id)));
    }

    /**
     * Retrieves all visible buildings for the current user.
     *
     * @return ResponseEntity containing a collection of BuildingDTO for visible buildings, HTTP status 200 OK
     */
    @Operation(summary = "Get all visible Buildings", description = "Get all visible Buildings for a User")
    @ApiResponse(responseCode = "200", description = "Fetched all Buildings of the User successfully")
    @GetMapping("/visible")
    public ResponseEntity<Collection<BuildingDTO>> getVisibleBuildings(){
        return ResponseEntity.ok(buildingService.getAllVisibleBuildings().stream().map(buildingMapper::mapTo).toList());
    }

    /**
     * Updates an existing building by its ID.
     *
     * @param id          The ID of the building to update
     * @param buildingDto The BuildingDTO containing updated data
     * @return ResponseEntity with the updated BuildingDTO (HTTP 200), or HTTP 404 if building not found
     */
    @Operation(summary = "Update a building by it's id", description = "Try to update a building with a BuildingDTO")
    @ApiResponse(responseCode = "200", description = "Update was successful")
    @ApiResponse(responseCode = "404", description = "For the given Id there was no building found")
    @ApiResponse(responseCode = "400", description = "The given BuildingDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The updated Building violates one or more constraints")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to update this building")
    @PatchMapping("/{id}")
    public ResponseEntity<BuildingDTO> updateBuilding(
            @Parameter(name = "id", description = "Id of the Building to update") @PathVariable Long id,
            @Valid @RequestBody BuildingDTO building) {
        return ResponseEntity.ok(buildingMapper.mapTo(buildingService.save(buildingMapper.mapFrom(building))));
    }

    /**
     * Creates a new building.
     *
     * @param buildingCreateDTO The DTO containing the data for the new building
     * @return ResponseEntity with the created BuildingDTO and HTTP status 201 Created
     */
    @Operation(summary = "Create a new building", description = "Create a new building based on the given BuildingCreateDTO")
    @ApiResponse(responseCode = "200", description = "New building was created successful")
    @ApiResponse(responseCode = "400", description = "The given BuildingCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created Building violates one or more constraints")
    @ApiResponse(responseCode = "403", description = "User is not create to update this building")
    @PostMapping("")
    public ResponseEntity<BuildingDTO> createBuilding(
            @Valid @RequestBody BuildingCreateDTO buildingCreateDTO){
        return ResponseEntity.ok(buildingMapper.mapTo(buildingService.save(buildingCreateMapper.mapFrom(buildingCreateDTO))));
    }

    /**
     * Deletes a building by its ID.
     *
     * @param id The ID of the building to delete
     * @return ResponseEntity with HTTP 204 No Content on success, or HTTP 404 if building not found
     */
    @Operation(summary = "Delete a building", description = "Delete a specific building by id")
    @ApiResponse(responseCode = "200", description = "The building was deleted successful")
    @ApiResponse(responseCode = "404", description = "For the given Id there was no building found")
    @ApiResponse(responseCode = "409", description = "The building could not be deleted successful")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to delete this building")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBuilding(
            @Parameter(name = "id", description = "Id of the building to delete") @PathVariable Long id
    ){
        buildingService.deleteBuilding(commonService.loadBuilding(id));
        return ResponseEntity.ok().build();
    }
}
