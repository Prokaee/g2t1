package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.NightModeStateWebappDTO;
import at.qe.skeleton.dtos.PlaybackStateFrontendDTO;
import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomCreateMapper;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@Tag(name = "Room Controller")
@RestController
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;

    private final RoomMapper roomMapper;

    private final RoomCreateMapper roomCreateMapper;

    private final CommonService commonService;

    public RoomController(RoomService roomService, RoomMapper roomMapper, RoomCreateMapper roomCreateMapper, CommonService commonService) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
        this.roomCreateMapper = roomCreateMapper;
        this.commonService = commonService;
    }


    @Operation(summary = "Get all Rooms", description = "Get all Rooms of the system")
    @ApiResponse(responseCode = "200", description = "Fetched all Rooms successfully")
    @ApiResponse(responseCode = "404", description = "No rooms found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to fetch all rooms of the system")
    @GetMapping("")
    public ResponseEntity<Collection<RoomDTO>> getAllRooms(){
        return ResponseEntity.ok(roomService.findAll().stream().map(roomMapper::mapTo).toList());
    }

    @Operation(summary = "Get all Rooms of a cluster", description = "Get all Rooms of a specific cluster by id")
    @ApiResponse(responseCode = "200", description = "Fetched all Rooms of the cluster successfully")
    @ApiResponse(responseCode = "404", description = "For the given id there was no cluster found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to access information for the given cluster")
    @GetMapping("/cluster/{id}")
    public ResponseEntity<Collection<RoomDTO>> getRoomByCluster(
            @Parameter(description = "Id of the cluster") @PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomsByCluster(id).stream().map(roomMapper::mapTo).toList());
    }

    @Operation(summary = "Get all visible Rooms", description = "Get all visible Rooms for a User")
    @ApiResponse(responseCode = "200", description = "Fetched all Rooms of the User successfully")
    @GetMapping("/visible")
    public ResponseEntity<Collection<RoomDTO>> getVisibleRooms(){
        return ResponseEntity.ok(roomService.getAllVisibleRooms().stream().map(roomMapper::mapTo).toList());
    }

    @Operation(summary = "Get a Room", description = "Fetch a specific Room by id")
    @ApiResponse(responseCode = "200", description = "Fetched Room successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no room was found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to access information for the given room")
    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoom(
            @Parameter(description = "Id of the room") @PathVariable Long id){
        return ResponseEntity.ok(roomMapper.mapTo(commonService.loadRoom(id)));
    }

    @Operation(summary = "update a room", description = "Update a specific room by id with a RoomDTO")
    @ApiResponse(responseCode = "200", description = "Updated Room successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no room was found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to update the given room")
    @ApiResponse(responseCode = "400", description = "The given RoomDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The updated Room violates one or more constraints")
    @PatchMapping("/{id}")
    public ResponseEntity<RoomDTO> updateRoom(
            @Parameter(description = "id of the room") @PathVariable Long id,
            @RequestBody RoomDTO roomDTO){
        return ResponseEntity.ok(roomMapper.mapTo(roomService.saveRoom(roomMapper.mapFrom(roomDTO))));
    }

    @Operation(summary = "Create a room", description = "Create a room with a RoomCreateDTO")
    @ApiResponse(responseCode = "200", description = "Created Room successfully")
    @ApiResponse(responseCode = "400", description = "The given RoomCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created Room violates one or more constraints")
    @PostMapping("")
    public ResponseEntity<RoomDTO> createRoom(@Valid @RequestBody RoomCreateDTO roomCreateDTO){
        return ResponseEntity.ok(roomMapper.mapTo(roomService.saveRoom(roomCreateMapper.mapFrom(roomCreateDTO))));
    }

    @Operation(summary = "Delete a room", description = "Delete a specific room by id")
    @ApiResponse(responseCode = "200", description = "Deleted Room successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no room was found")
    @ApiResponse(responseCode = "409", description = "The given Room could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete the given room")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(
            @Parameter(description = "id of the room") @PathVariable Long id){
        roomService.deleteRoom(commonService.loadRoom(id));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get current NightModeState for a room", description = "Get current NightModeState for a room by id")
    @ApiResponse(responseCode = "200", description = "Fetched Night-Mode successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no room was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete the given room")
    @ApiResponse(responseCode = "500", description = "No RaspberryPi could be reached")
    @ApiResponse(responseCode = "407", description = "Some RaspberryPis could be reached")
    @GetMapping("/night-mode/{id}")
    public ResponseEntity<NightModeStateWebappDTO> getNightMode(@PathVariable Long id){
        return buildResponse(roomService.getNightModeState(id));
    }

    private ResponseEntity<NightModeStateWebappDTO> buildResponse(NightModeStateWebappDTO nightModeStateWebappDTO) {
        if(nightModeStateWebappDTO.errors().isEmpty()) {
            return ResponseEntity.ok(nightModeStateWebappDTO);
        } else if (nightModeStateWebappDTO.isNightModeActive() == null) {
            return ResponseEntity.internalServerError().body(nightModeStateWebappDTO);
        }
        return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(nightModeStateWebappDTO);
    }
}
