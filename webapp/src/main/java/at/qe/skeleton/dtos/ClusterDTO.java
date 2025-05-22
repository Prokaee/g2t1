package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a cluster.
 * <p>
 * This DTO contains full information about a cluster, including playback state,
 * associated playlists, currently playing song, network, connected Raspberry Pis, and rooms.
 * It is typically used for retrieving and displaying cluster data in RESTful API responses.
 *
 * <p>Swagger/OpenAPI annotations are used to assist in generating accurate API documentation.
 *
 * @param id                The unique identifier of the cluster.
 * @param playlist1         The ID of the first playlist assigned to the cluster.
 * @param playlist2         The ID of the second playlist assigned to the cluster.
 * @param isPlaying         Indicates whether the cluster is currently playing music.
 * @param currentSongId     The ID of the currently playing song, if any.
 * @param currentPlaylistId The ID of the playlist from which the current song is playing.
 * @param network           The ID of the network to which the cluster is connected.
 * @param raspberryPis      A set of Raspberry Pi device IDs that are part of the cluster.
 * @param rooms             A set of room IDs where the cluster is deployed.
 * @param name              The name assigned to the cluster.
 */
public record ClusterDTO (
        Long id,
        Long playlist1,
        Long playlist2,
        Boolean isPlaying,
        Long currentSongId,
        Long currentPlaylistId,
        Long network,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> raspberryPis,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> rooms,
        String name
) {}