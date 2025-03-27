package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.NetworkCreateDTO;
import at.qe.skeleton.dtos.NetworkDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@Tag(name = "Network Controller")
@RestController
@RequestMapping("/api/network")
public class NetworkController {

    @Operation(summary = "Get all Networks by User", description = "Get all Networks by User id.")
    @ApiResponse(responseCode = "200", description = "Networks returned.")
    @ApiResponse(responseCode = "404", description = "No User found.")
    @GetMapping("/user/{id}")
    public ResponseEntity<Collection<NetworkDTO>> getNetworksByUser(
            @Parameter(name = "id", description = "The id of the User to get Networks from.")
            @PathVariable Long id) {
        return ResponseEntity.ok(List.of(new NetworkDTO(5000L, null, null, "Hello Network!")));
    }

    @Operation(summary = "Get all Networks", description = "Get all existing Networks.")
    @ApiResponse(responseCode = "200", description = "Networks returned.")
    @ApiResponse(responseCode = "404", description = "No Users found.")
    @GetMapping("")
    public ResponseEntity<Collection<NetworkDTO>> getNetworks() {
        return ResponseEntity.ok(List.of(new NetworkDTO(5000L, null, null, "Hello Network!")));
    }

    @Operation(summary = "Create a Network", description = "Create a new Network.")
    @ApiResponse(responseCode = "201", description = "Network created.")
    @ApiResponse(responseCode = "409", description = "Network already exists.")
    @PostMapping("")
    public ResponseEntity<NetworkDTO> createNetwork(@RequestBody NetworkCreateDTO networkDTO) {
        return ResponseEntity.ok(new NetworkDTO(5000L, null, null, "Hello Network!"));
    }

    @Operation(summary = "Update a Network", description = "Update a Network by id.")
    @ApiResponse(responseCode = "200", description = "Network updated.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @PatchMapping("/{id}")
    public ResponseEntity<NetworkDTO> updateNetwork(
            @Parameter(name = "id", description = "Network updated.")
            @PathVariable Long id,
            @RequestBody NetworkDTO networkDTO) {
        return ResponseEntity.ok(new NetworkDTO(5000L, null, null, "Hello Network!"));
    }

    @Operation(summary = "Delete a Network", description = "Delete a Network by id.")
    @ApiResponse(responseCode = "204", description = "Network deleted.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNetwork(
            @Parameter(name = "id", description = "Network deleted.")
            @PathVariable Long id,
            @RequestBody NetworkDTO networkDTO) {
        return ResponseEntity.noContent().build();
    }
}
