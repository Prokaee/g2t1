package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.dtos.ClusterDTO;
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

@Tag(name = "Cluster Controller")
@RestController
@RequestMapping("/api/cluster")
public class ClusterController {
    @Operation(summary = "Get all Clusters by Network", description = "Get all Clusters by Network id.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Network found.")
    @GetMapping("/network/{id}")
    public ResponseEntity<Collection<ClusterDTO>> getClustersByNetwork(
            @Parameter(name = "id", description = "The id of the Network to get Clusters from.")
            @PathVariable Long id) {
        return ResponseEntity.ok(
                List.of(new ClusterDTO(5000L,
                        null,
                        null,
                        null,
                        5000L,
                        null,
                        null,
                        "Hello Cluster!",
                        false,
                        false)));
    }

    @Operation(summary = "Get all Clusters", description = "Get all existing Clusters.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Clusters found.")
    @GetMapping("")
    public ResponseEntity<Collection<ClusterDTO>> getClusters() {
        return ResponseEntity.ok(List.of(new ClusterDTO(5000L,
                null,
                null,
                null,
                5000L,
                null,
                null,
                "Hello Cluster!",
                false,
                false)));
    }

    @Operation(summary = "Create a Cluster", description = "Create a new Cluster.")
    @ApiResponse(responseCode = "201", description = "Cluster created.")
    @ApiResponse(responseCode = "409", description = "Cluster already exists.")
    @PostMapping("")
    public ResponseEntity<ClusterDTO> createCluster(@RequestBody ClusterCreateDTO clusterDTO) {
        return ResponseEntity.ok(new ClusterDTO(5000L,
                null,
                null,
                null,
                5000L,
                null,
                null,
                "Hello Cluster!",
                false,
                false));
    }

    @Operation(summary = "Update a Cluster", description = "Update a Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/{id}")
    public ResponseEntity<ClusterDTO> updateCluster(
            @Parameter(name = "id", description = "Cluster updated.")
            @PathVariable Long id,
            @RequestBody ClusterDTO clusterDTO) {
        return ResponseEntity.ok(new ClusterDTO(5000L,
                null,
                null,
                null,
                5000L,
                null,
                null,
                "Hello Cluster!",
                false,
                false));
    }

    @Operation(summary = "Delete a Cluster", description = "Delete a Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Cluster deleted.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(
            @Parameter(name = "id", description = "Cluster deleted.")
            @PathVariable Long id,
            @RequestBody ClusterDTO clusterDTO) {
        return ResponseEntity.noContent().build();
    }
}
