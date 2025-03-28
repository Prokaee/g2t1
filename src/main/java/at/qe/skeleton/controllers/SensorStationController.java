package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Tag(name = "SensorStation Controller")
@RequestMapping("/api/sensorStation")
public class SensorStationController {

    @Operation(summary = "Get all SensorStations", description = "Query all existing SensorStations")
    @ApiResponse(responseCode = "200", description = "All SensorStations returned")
    @ApiResponse(responseCode = "404", description = "No SensorStations found")
    @GetMapping("")
    public ResponseEntity<Collection<SensorStationDTO>> getAllSensorStations() {
        return ResponseEntity.ok(List.of(new SensorStationDTO(1L, 1L, 1L)));
    }

    @Operation(summary = "Get all SensorStations of some RaspberryPi",
            description = "Query all SensorStations that are assigned to the given RaspberryPi")
    @ApiResponse(responseCode = "200", description = "Returned SensorStations successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given RaspberryPi")
    @GetMapping("/raspberryPi/{id}")
    public ResponseEntity<Collection<SensorStationDTO>> getSensorStationByRaspberryPi(
            @Parameter(description = "Id of the RaspberryPi")@PathVariable Long id) {
        return ResponseEntity.ok(List.of(new SensorStationDTO(1L, 1L, id)));
    }
    
    @Operation(summary = "Get all SensorStations of some room", 
            description = "Query all SensorStations assigned to the given room")
    @ApiResponse(responseCode = "200", description = "Returned SensorStations successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no Room was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given Room")
    @GetMapping("/room/{id}")
    public ResponseEntity<Collection<SensorStationDTO>> getSensorStationByRoom(
            @Parameter(description = "Id of the room") @PathVariable Long id
    ){
        return ResponseEntity.ok(List.of(new SensorStationDTO(1L, id, 1L)));
    }

    @Operation(summary = "Get a specific SensorStation", description = "Query a specific SensorStation by id")
    @ApiResponse(responseCode = "200", description = "Returned SensorStation successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no SensorStation was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access Information about the given SensorStation")
    @GetMapping("/{id}")
    public ResponseEntity<SensorStationDTO> getSensorStation(
            @Parameter(description = "Id of the SensorStation") @PathVariable Long id
    ){
        return ResponseEntity.ok(new SensorStationDTO(id, 1L, 1L));
    }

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
        return ResponseEntity.ok(sensorStationDTO);
    }

    @Operation(summary = "Create a new SensorStation", description = "Create a new SensorStation with a valid" +
            "SensorStationCreateDTO")
    @ApiResponse(responseCode = "200", description = "The SensorStation was created successfully")
    @ApiResponse(responseCode = "400", description = "The given SensorStationCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created SensorStation violates one or more constraints")
    @PostMapping("")
    public ResponseEntity<SensorStationDTO> createSensorStation(
            @Valid @RequestBody SensorStationCreateDTO sensorStationCreateDTO
    ){
        return ResponseEntity.ok(new SensorStationDTO(1L,
                sensorStationCreateDTO.room(),
                sensorStationCreateDTO.raspberryPi()));
    }
    @Operation(summary = "Delete a SensorStation", description = "Delete a SensorStation by Id")
    @ApiResponse(responseCode = "200", description = "The SensorStation was deleted successfully")
    @ApiResponse(responseCode = "404", description = "For the given Id no SensorStation was found")
    @ApiResponse(responseCode = "409", description = "The SensorStation could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete the given SensorStation")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSensorStation(
            @Parameter(description = "Id of the SensorStation") @PathVariable Long id
    ){
        return ResponseEntity.ok().build();
    }
}
