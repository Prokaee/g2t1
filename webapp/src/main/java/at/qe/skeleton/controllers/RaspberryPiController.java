package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.mappers.RaspberryPiMapper;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.RaspberryPiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Tag(name = "RaspberryPi Controller")
@RestController
@RequestMapping("/api/raspberryPi")
public class RaspberryPiController {

    private final RaspberryPiService raspberryPiService;
    private final RaspberryPiMapper raspberryPiMapper;

    public RaspberryPiController(RaspberryPiService raspberryPiService, RaspberryPiMapper raspberryPiMapper) {
        this.raspberryPiService = raspberryPiService;
        this.raspberryPiMapper = raspberryPiMapper;
    }

    @Operation(summary = "Get all RaspberryPis", description = "Fetch all RaspberryPis of the system")
    @ApiResponse(responseCode = "200", description = "Fetched all RaspberryPis successfully")
    @ApiResponse(responseCode = "404", description = "Found no RaspberryPis")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to fetch all RaspberryPis of the System")
    @GetMapping("")
    public ResponseEntity<Collection<RaspberryPiDTO>> getAllRaspberryPi() {
        return ResponseEntity.ok(List.of(new RaspberryPiDTO(1L, 1L, new HashSet<>())));
    }

    @Operation(summary = "Get all RaspberryPis of a cluster", description = "Fetch all RaspberryPis of the cluster")
    @ApiResponse(responseCode = "200", description = "Fetched all RaspberryPis of the cluster successfully")
    @ApiResponse(responseCode = "404", description = "Found no RaspberryPis in the cluster")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access information of the given cluster")
    @GetMapping("/cluster/{id}")
    public ResponseEntity<Collection<RaspberryPiDTO>> getAllRaspberryPiByCluster(
            @Parameter(description = "Id of the cluster") @PathVariable Long id) {
        return ResponseEntity.ok(List.of(new RaspberryPiDTO(1L, id, new HashSet<>())));
    }

    @Operation(summary = "Get a RaspberryPi", description = "Get a specific RaspberryPi by id")
    @ApiResponse(responseCode = "200", description = "Fetched RaspberryPi successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to access information about this Raspberrypi")
    @GetMapping("/{id}")
    public ResponseEntity<RaspberryPiDTO> getRaspberryPi(
            @Parameter(description = "id of the raspberryPi") @PathVariable Long id
    ){
        return ResponseEntity.ok(new RaspberryPiDTO(id, 1L, new HashSet<>()));
    }

    @Operation(summary = "Get a RaspberryPi by Generated ID", description = "Get a specific RaspberryPi by its Generated ID.")
    @ApiResponse(responseCode = "200", description = "Returned RaspberryPi.")
    @ApiResponse(responseCode = "404", description = "No RaspberryPi found.")
    @ApiResponse(responseCode = "403", description = "User unauthorized.")
    @GetMapping("/generated-id/{id}")
    public ResponseEntity<RaspberryPiDTO> getRaspberryPiByGeneratedId(
            @Parameter(description = "id of the raspberryPi") @PathVariable Long id
    ){
        return ResponseEntity.ok(raspberryPiMapper.mapTo(raspberryPiService.findRaspberryPiByGeneratedId(id)));
    }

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
        return ResponseEntity.ok(raspberryPiDTO);
    }

    @Operation(summary = "Create a RaspberryPi", description = "Create a RaspberryPi with a given RaspberryPiCreateDTO")
    @ApiResponse(responseCode = "200", description = "The RaspberryPi was created successfully")
    @ApiResponse(responseCode = "400", description = "The given RaspberryPiCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created RaspberryPi violates one or more constraints")
    @PostMapping("")
    public ResponseEntity<RaspberryPiDTO> createRaspberryPi(
            @Valid @RequestBody RaspberryPiCreateDTO raspberryPiCreateDTO
    ){
        return ResponseEntity.ok(new RaspberryPiDTO(1L, raspberryPiCreateDTO.cluster(), new HashSet<>()));
    }

    @Operation(summary = "Delete a raspberryPi", description = "Delete a specific RaspberryPi by id")
    @ApiResponse(responseCode = "200", description = "The RaspberryPi was deleted successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "409", description = "The given RaspberryPi could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete this RaspberryPi")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRaspberryPi(
            @Parameter(description = "id of the RaspberryPi") @PathVariable Long id
    ){
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Registration of a raspberryPi", description = "Register a raspberryPi by its id")
    @ApiResponse(responseCode = "200", description = "The RaspberryPi was registered successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no RaspberryPi was found")
    @ApiResponse(responseCode = "403", description = "The generated raspberryPiID does not match with the provided one")
    @ApiResponse(responseCode = "400", description = "The given RaspberryPiDTO was invalid")
    @PatchMapping("/register/{id}")
    public ResponseEntity<Void> registerRaspberryPi(
            @Parameter(description = "Id of the raspberryPi")@PathVariable Long id,
            @Valid @RequestBody RaspberryPiDTO raspberryPiDTO){
        return ResponseEntity.ok().build();
    }
}
