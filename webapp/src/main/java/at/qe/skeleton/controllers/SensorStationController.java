package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.mappers.SensorStationCreateMapper;
import at.qe.skeleton.mappers.SensorStationMapper;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SensorStationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * REST controller for managing SensorStations.
 * Provides endpoints to create, read, update, and delete SensorStations,
 * as well as querying SensorStations by RaspberryPi or Room.
 * All responses are wrapped in ResponseEntity with appropriate HTTP status codes.
 */
@RestController
@Tag(name = "SensorStation Controller")
@RequestMapping("/api/sensorStation")
public class SensorStationController {

    private final SensorStationService sensorStationService;

    private final CommonService commonService;

    private final SensorStationMapper sensorStationMapper;

    private final SensorStationCreateMapper sensorStationCreateMapper;

    @Autowired
    public SensorStationController(SensorStationService sensorStationService, CommonService commonService, SensorStationMapper sensorStationMapper, SensorStationCreateMapper sensorStationCreateMapper) {
        this.sensorStationService = sensorStationService;
        this.commonService = commonService;
        this.sensorStationMapper = sensorStationMapper;
        this.sensorStationCreateMapper = sensorStationCreateMapper;
    }

    /**
     * Retrieves all existing SensorStations.
     *
     * @return ResponseEntity containing a collection of all SensorStationDTOs with HTTP status 200.
     */
    @Operation(summary = "Get all SensorStations", description = "Query all existing SensorStations")
    @ApiResponse(responseCode = "200", description = "All SensorStations returned")
    @ApiResponse(responseCode = "404", description = "No SensorStations found")
    @GetMapping("")
    public ResponseEntity<Collection<SensorStationDTO>> getAllSensorStations() {
        return ResponseEntity.ok(sensorStationService.findAll().stream().map(sensorStationMapper::mapTo).toList());
    }

    /**
     * Retrieves all SensorStations assigned to a specific RaspberryPi.
     *
     * @param id the ID of the RaspberryPi
     * @return ResponseEntity containing a collection of SensorStationDTOs related to the given RaspberryPi with HTTP status 200.
     */
    @Operation(summary = "Get all SensorStations of some RaspberryPi",
            description = "Query all SensorStations that are assigned to the given RaspberryPi")
    @ApiResponse(responseCode = "200", description = "Returned SensorStations successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given RaspberryPi")
    @GetMapping("/raspberryPi/{id}")
    public ResponseEntity<Collection<SensorStationDTO>> getSensorStationByRaspberryPi(
            @Parameter(description = "Id of the RaspberryPi")@PathVariable Long id) {
        return ResponseEntity.ok(sensorStationService.findSensorStationByRaspberryPi(commonService.loadRaspberryPi(id))
                .stream().map(sensorStationMapper::mapTo).toList());
    }

    /**
     * Retrieves all SensorStations assigned to a specific room.
     *
     * @param id the ID of the room
     * @return ResponseEntity containing a collection of SensorStationDTOs assigned to the given room with HTTP status 200.
     */
    @Operation(summary = "Get all SensorStations of some room", 
            description = "Query all SensorStations assigned to the given room")
    @ApiResponse(responseCode = "200", description = "Returned SensorStations successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no Room was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given Room")
    @GetMapping("/room/{id}")
    public ResponseEntity<Collection<SensorStationDTO>> getSensorStationByRoom(
            @Parameter(description = "Id of the room") @PathVariable Long id
    ){
        return ResponseEntity.ok(sensorStationService.findSensorStationsByRoom(commonService.loadRoom(id)).stream().map(sensorStationMapper::mapTo).toList());
    }

    /**
     * Retrieves a specific SensorStation by its ID.
     *
     * @param id the ID of the SensorStation
     * @return ResponseEntity containing the SensorStationDTO with HTTP status 200.
     */
    @Operation(summary = "Get a specific SensorStation", description = "Query a specific SensorStation by id")
    @ApiResponse(responseCode = "200", description = "Returned SensorStation successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no SensorStation was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given SensorStation")
    @GetMapping("/{id}")
    public ResponseEntity<SensorStationDTO> getSensorStation(
            @Parameter(description = "Id of the SensorStation") @PathVariable Long id
    ){
        return ResponseEntity.ok(sensorStationMapper.mapTo(commonService.loadSensorStation(id)));
    }

    /**
     * Retrieves all SensorStations visible to the current user.
     *
     * @return ResponseEntity containing a collection of visible SensorStationDTOs with HTTP status 200.
     */
    @Operation(summary = "Get all visible SensorStations", description = "Get all visible SensorStations for a User")
    @ApiResponse(responseCode = "200", description = "Fetched all SensorStations of the User successfully")
    @GetMapping("/visible")
    public ResponseEntity<Collection<SensorStationDTO>> getVisibleSensorStations(){
        return ResponseEntity.ok(sensorStationService.getAllVisibleSensorStations().stream().map(sensorStationMapper::mapTo).toList());
    }

    /**
     * Updates an existing SensorStation identified by its ID using the provided SensorStationDTO.
     *
     * @param id the ID of the SensorStation to update
     * @param sensorStationDTO the DTO containing updated SensorStation data
     * @return ResponseEntity containing the updated SensorStationDTO with HTTP status 200.
     */
    @Operation(summary = "Update a SensorStation",
            description = "Update a specific SensorStation by Id with the given SensorStationDTO")
    @ApiResponse(responseCode = "200", description = "Updated SensorStation successfully")
    @ApiResponse(responseCode = "404", description = "For the given Id no SensorStation was found")
    @ApiResponse(responseCode = "400", description = "The given SensorStationDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The updated SensorStation violates one ore more constraints")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to update the given SensorStation")
    @PatchMapping("/{id}")
    public ResponseEntity<SensorStationDTO> updateSensorStation(
            @Parameter(description = "Id of the SensorStation to update") @PathVariable Long id,
            @Valid @RequestBody SensorStationDTO sensorStationDTO){
        return ResponseEntity.ok(sensorStationMapper.mapTo(sensorStationService.saveSensorStation(sensorStationMapper.mapFrom(sensorStationDTO))));
    }

    /**
     * Creates a new SensorStation from the provided SensorStationCreateDTO.
     *
     * @param sensorStationCreateDTO the DTO containing creation data for the new SensorStation
     * @return ResponseEntity containing the created SensorStationDTO with HTTP status 200.
     */
    @Operation(summary = "Create a new SensorStation", description = "Create a new SensorStation with a valid" +
            "SensorStationCreateDTO")
    @ApiResponse(responseCode = "200", description = "The SensorStation was created successfully")
    @ApiResponse(responseCode = "400", description = "The given SensorStationCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created SensorStation violates one or more constraints")
    @PostMapping("")
    public ResponseEntity<SensorStationDTO> createSensorStation(
            @Valid @RequestBody SensorStationCreateDTO sensorStationCreateDTO
    ){
        return ResponseEntity.ok(sensorStationMapper.mapTo(sensorStationService.saveSensorStation(sensorStationCreateMapper.mapFrom(sensorStationCreateDTO))));
    }

    /**
     * Deletes a SensorStation identified by its ID.
     *
     * @param id the ID of the SensorStation to delete
     * @return ResponseEntity with empty body and HTTP status 200.
     */
    @Operation(summary = "Delete a SensorStation", description = "Delete a SensorStation by Id")
    @ApiResponse(responseCode = "200", description = "The SensorStation was deleted successfully")
    @ApiResponse(responseCode = "404", description = "For the given Id no SensorStation was found")
    @ApiResponse(responseCode = "409", description = "The SensorStation could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete the given SensorStation")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSensorStation(
            @Parameter(description = "Id of the SensorStation") @PathVariable Long id
    ){
        sensorStationService.deleteSensorStation(commonService.loadSensorStation(id));
        return ResponseEntity.ok().build();
    }
}
