package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.ClusterCreateDTO;
import at.qe.skeleton.dtos.ClusterDTO;
import at.qe.skeleton.dtos.PlaybackStateFrontendDTO;
import at.qe.skeleton.dtos.PlaybackStateRaspberryPiDTO;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.CommonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * REST Controller for managing Clusters.
 * Provides endpoints to create, read, update, delete, merge, split,
 * and manage various settings of Clusters.
 */
@Tag(name = "Cluster Controller")
@RestController
@RequestMapping("/api/cluster")
public class ClusterController {
    private final CommonService commonService;
    private final ClusterService clusterService;
    private final ClusterMapper clusterMapper;
    private final ClusterCreateMapper clusterCreateMapper;

    @Autowired
    public ClusterController(CommonService commonService, ClusterService clusterService, ClusterMapper clusterMapper, ClusterCreateMapper clusterCreateMapper) {
        this.commonService = commonService;
        this.clusterService = clusterService;
        this.clusterMapper = clusterMapper;
        this.clusterCreateMapper = clusterCreateMapper;
    }

    /**
     * Retrieves all clusters associated with a specific network by network id.
     *
     * @param id The id of the network.
     * @return ResponseEntity containing a collection of ClusterDTO objects.
     */
    @Operation(summary = "Get all Clusters by Network", description = "Get all Clusters by Network id.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Network found.")
    @GetMapping("/network/{id}")
    public ResponseEntity<Collection<ClusterDTO>> getClustersByNetwork(
            @Parameter(name = "id", description = "The id of the Network to get Clusters from.")
            @PathVariable Long id) {
        return ResponseEntity
                .ok(clusterService.getAllClustersByNetwork(id).stream()
                        .map(clusterMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    /**
     * Retrieves all clusters associated with a specific user by user id.
     *
     * @param id The id of the user.
     * @return ResponseEntity containing a collection of ClusterDTO objects.
     */
    @Operation(summary = "Get all Clusters by User", description = "Get all existing Clusters by User id.")
    @ApiResponse(responseCode = "200", description = "Clusters returned.")
    @ApiResponse(responseCode = "404", description = "No Clusters found.")
    @GetMapping("/user/{id}")
    public ResponseEntity<Collection<ClusterDTO>> getClustersByUser(
            @Parameter(name = "id", description = "The id of the User to get Cluster from.")
            @PathVariable Long id) {
        return ResponseEntity
                .ok(clusterService.getAllClustersByUser(id).stream()
                        .map(clusterMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    /**
     * Retrieves all existing clusters.
     *
     * @return ResponseEntity containing a collection of ClusterDTO objects.
     */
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

    /**
     * Retrieves a specific cluster by id.
     *
     * @param id The id of the cluster.
     * @return ResponseEntity containing the ClusterDTO.
     */
    @Operation(summary = "Get a Cluster", description = "Get an existing Cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster returned.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @GetMapping("/{id}")
    public ResponseEntity<ClusterDTO> getCluster(
            @Parameter(name = "id", description = "id of the cluster to get.") @PathVariable Long id) {
        return ResponseEntity
                .ok(clusterMapper.mapTo(commonService.loadCluster(id)));
    }

    /**
     * Creates a new cluster.
     *
     * @param clusterDTO DTO containing data for the cluster creation.
     * @return ResponseEntity containing the created ClusterDTO.
     */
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

    /**
     * Updates an existing cluster by id.
     *
     * @param id         The id of the cluster to update.
     * @param clusterDTO DTO containing updated cluster data.
     * @return ResponseEntity containing the updated ClusterDTO.
     */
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

    /**
     * Deletes a cluster by id.
     *
     * @param id The id of the cluster to delete.
     * @return ResponseEntity with no content.
     */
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

    /**
     * Merges two clusters identified by their ids.
     *
     * @param id1 The id of the first cluster.
     * @param id2 The id of the second cluster.
     * @return ResponseEntity containing the merged ClusterDTO.
     */
    @Operation(summary = "Merge two Clusters", description = "Merge two Clusters by id.")
    @ApiResponse(responseCode = "200", description = "Cluster merged.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("/merge/{id1}/{id2}")
    public ResponseEntity<ClusterDTO> mergeClusters(
            @Parameter(name = "id1", description = "First Cluster to be merged.")
            @PathVariable Long id1,
            @Parameter(name = "id2", description = "Second Cluster to be merged.")
            @PathVariable Long id2) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clusterMapper.mapTo(clusterService.mergeClusters(id1, id2)));
    }

    /**
     * Splits a cluster by id into a new cluster using provided data.
     *
     * @param id               The id of the cluster to split.
     * @param clusterCreateDTO DTO containing data for the new split cluster.
     * @return ResponseEntity containing the newly created ClusterDTO.
     */
    @Operation(summary = "Split Cluster", description = "Split Cluster by id.")
    @ApiResponse(responseCode = "200", description = "Cluster created.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @PostMapping("/split/{id}")
    public ResponseEntity<ClusterDTO> splitCluster(
            @Parameter(name = "id", description = "Cluster to be split.")
            @PathVariable Long id,
            @RequestBody ClusterCreateDTO clusterCreateDTO) {
        return ResponseEntity
                .ok(clusterMapper.mapTo(clusterService.splitCluster(id, clusterCreateMapper.mapFrom(clusterCreateDTO))));
    }

    /**
     * Activates EcoMode settings for a specific cluster.
     *
     * @param id The id of the cluster.
     * @return ResponseEntity with no content.
     */
    @Operation(summary = "Activate EcoMode settings", description = "Activate EcoMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/eco-mode/activate/{id}")
    public ResponseEntity<Void> activateEcoMode(
            @Parameter(name = "id", description = "The id of the cluster to activate EcoMode for.")
            @PathVariable Long id) {
        clusterService.activateEcoMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivates EcoMode settings for a specific cluster.
     *
     * @param id The id of the cluster.
     * @return ResponseEntity with no content.
     */
    @Operation(summary = "Deactivate EcoMode settings", description = "Deactivate EcoMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/eco-mode/deactivate/{id}")
    public ResponseEntity<Void> deactivateEcoMode(
            @Parameter(name = "id", description = "The id of the cluster to deactivate EcoMode for.")
            @PathVariable Long id) {
        clusterService.deactivateEcoMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Activates TimedPlayback settings for the cluster identified by the given ID.
     *
     * @param id the ID of the cluster to activate TimedPlayback for
     * @return a ResponseEntity with no content if activation was successful, or 404 if cluster not found
     */
    @Operation(summary = "Activate TimedPlayback settings", description = "Activate TimedPlayback settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/timed-playback/activate/{id}")
    public ResponseEntity<Void> activateTimedPlayback(
            @Parameter(name = "id", description = "The id of the cluster to activate TimedPlayback for.")
            @PathVariable Long id) {
        clusterService.activateTimedPlayback(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivates TimedPlayback settings for the cluster identified by the given ID.
     *
     * @param id the ID of the cluster to deactivate TimedPlayback for
     * @return a ResponseEntity with no content if deactivation was successful, or 404 if cluster not found
     */
    @Operation(summary = "Deactivate TimedPlayback settings", description = "Deactivate TimedPlayback settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/timed-playback/deactivate/{id}")
    public ResponseEntity<Void> deactivateTimedPlayback(
            @Parameter(name = "id", description = "The id of the cluster to deactivate TimedPlayback for.")
            @PathVariable Long id) {
        clusterService.deactivateTimedPlayback(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Activates NightMode settings for the cluster identified by the given ID.
     *
     * @param id the ID of the cluster to activate NightMode for
     * @return a ResponseEntity with no content if activation was successful, or 404 if cluster not found
     */
    @Operation(summary = "Activate NightMode settings", description = "Activate NightMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "activated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/night-mode/activate/{id}")
    public ResponseEntity<Void> activateNightMode(
            @Parameter(name = "id", description = "The id of the cluster to activate NightMode for.")
            @PathVariable Long id) {
        clusterService.activateNightMode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deactivates NightMode settings for the cluster identified by the given ID.
     *
     * @param id the ID of the cluster to deactivate NightMode for
     * @return a ResponseEntity with no content if deactivation was successful, or 404 if cluster not found
     */
    @Operation(summary = "Deactivate NightMode settings", description = "Deactivate NightMode settings for Cluster by id.")
    @ApiResponse(responseCode = "204", description = "deactivated.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PatchMapping("/night-mode/deactivate/{id}")
    public ResponseEntity<Void> deactivateNightMode(
            @Parameter(name = "id", description = "The id of the cluster to deactivate NightMode for.")
            @PathVariable Long id) {
        clusterService.deactivateNightMode(id);
        return ResponseEntity.noContent().build();
    }


    /**
     * Retrieves the playback information for the cluster identified by the given ID.
     *
     * @param id the ID of the cluster
     * @return a ResponseEntity containing PlaybackStateFrontendDTO with the playback information,
     *         returns HTTP 200 OK if no Raspberry Pi failures,
     *         HTTP 500 Internal Server Error if the cluster ID is null,
     *         or HTTP 207 Multi-Status if there are failed Raspberry Pi devices
     * @throws ExecutionException if retrieval fails during asynchronous execution
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @GetMapping("/{id}/playback-information")
    public ResponseEntity<PlaybackStateFrontendDTO> getPlaybackInformation(@Parameter (description = "Id of the cluster.") @PathVariable Long id) throws ExecutionException, InterruptedException {
        return buildResponse(clusterService.getPlaybackState(id));
    }

    /**
     * Builds the appropriate ResponseEntity based on the playback state.
     *
     * @param playbackStateFrontendDTO the playback state data transfer object
     * @return ResponseEntity with status 200 if no failures,
     *         500 if cluster ID is null,
     *         or 207 Multi-Status if some Raspberry Pi devices failed
     */
    private ResponseEntity<PlaybackStateFrontendDTO> buildResponse(PlaybackStateFrontendDTO playbackStateFrontendDTO) {
        if(playbackStateFrontendDTO.failedRaspberryPies().isEmpty()) {
            return ResponseEntity.ok(playbackStateFrontendDTO);
        } else if (playbackStateFrontendDTO.clusterId() == null) {
            return ResponseEntity.internalServerError().body(playbackStateFrontendDTO);
        }
        return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(playbackStateFrontendDTO);
    }
}
