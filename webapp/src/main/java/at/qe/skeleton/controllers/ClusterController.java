package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.NetworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.stream.Collectors;

@Tag(name = "Cluster Controller")
@RestController
@RequestMapping("/api/cluster")
public class ClusterController {
    private final CommonService commonService;
    private final ClusterService clusterService;
    private final ClusterMapper clusterMapper;
    private final NetworkService networkService;
    private final ClusterCreateMapper clusterCreateMapper;

    @Autowired
    public ClusterController(CommonService commonService, ClusterService clusterService, ClusterMapper clusterMapper, NetworkService networkService, ClusterCreateMapper clusterCreateMapper) {
        this.commonService = commonService;
        this.clusterService = clusterService;
        this.clusterMapper = clusterMapper;
        this.networkService = networkService;
        this.clusterCreateMapper = clusterCreateMapper;
    }

    @Operation(summary = "Get all Clusters by Network", description = "Get all Clusters by Network id.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Network found.")
    @GetMapping("/network/{id}")
    public ResponseEntity<Collection<ClusterDTO>> getClustersByNetwork(
            @Parameter(name = "id", description = "The id of the Network to get Clusters from.")
            @PathVariable Long id) {
        return ResponseEntity
                .ok(commonService.loadNetwork(id).getClusters().stream()
                        .map(clusterMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    @Operation(summary = "Get all Clusters", description = "Get all existing Clusters.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Clusters found.")
    @GetMapping("")
    public ResponseEntity<Collection<ClusterDTO>> getAllClusters() {
        return ResponseEntity
                .ok(clusterService.getAllClusters().stream()
                        .map(clusterMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    @Operation(summary = "Create a Cluster", description = "Create a new Cluster.")
    @ApiResponse(responseCode = "201", description = "Cluster created.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("")
    public ResponseEntity<ClusterDTO> createCluster(@RequestBody ClusterCreateDTO clusterDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clusterMapper.mapTo(clusterService.saveCluster(clusterCreateMapper.mapFrom(clusterDTO))));
    }

    @Operation(summary = "Update a Cluster", description = "Update a Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PatchMapping("/{id}")
    public ResponseEntity<ClusterDTO> updateCluster(
            @Parameter(name = "id", description = "Cluster updated.")
            @PathVariable Long id,
            @RequestBody ClusterDTO clusterDTO) {
        if (!id.equals(clusterDTO.id())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(clusterMapper.mapTo(clusterService.saveCluster(clusterMapper.mapFrom(clusterDTO))));
    }

    @Operation(summary = "Delete a Cluster", description = "Delete a Cluster by id.")
    @ApiResponse(responseCode = "204", description = "Cluster deleted.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(
            @Parameter(name = "id", description = "Cluster deleted.")
            @PathVariable Long id) {
        clusterService.deleteCluster(commonService.loadCluster(id));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Merge two Clusters", description = "Merge two Clusters by id.")
    @ApiResponse(responseCode = "200", description = "Cluster created.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("/merge/{id1}/{id2}")
    public ResponseEntity<ClusterDTO> mergeClusters(
            @Parameter(name = "id1", description = "First Cluster to be merged.")
            @PathVariable Long id1,
            @Parameter(name = "id2", description = "Second Cluster to be merged.")
            @PathVariable Long id2,
            @RequestBody ClusterDTO clusterDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clusterMapper.mapTo(clusterService.mergeClusters(id1, id2, clusterMapper.mapFrom(clusterDTO))));
    }

    @Operation(summary = "AutoMerge two Clusters", description = "Automatically merge two Clusters by id.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("/auto-merge/{id1}/{id2}")
    public ResponseEntity<ClusterDTO> autoMergeClusters(
            @Parameter(name = "id1", description = "The id of the Cluster to be merged into.")
            @PathVariable Long id1,
            @Parameter(name = "id2", description = "The id of the Cluster to be merged from.")
            @PathVariable Long id2) {
        return ResponseEntity
                .ok(clusterMapper.mapTo(clusterService.autoMergeClusters(id1, id2)));
    }

    @Operation(summary = "Split Cluster", description = "Split Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Cluster created.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("/split/{id}")
    public ResponseEntity<ClusterDTO> splitCluster(
            @Parameter(name = "id", description = "Cluster to be split.")
            @PathVariable Long id,
            @RequestBody ClusterCreateDTO clustercreateDTO) {
        return ResponseEntity
                .ok(clusterMapper.mapTo(clusterService.splitCluster(id, clusterCreateMapper.mapFrom(clustercreateDTO))));
    }
}
