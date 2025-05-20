package at.qe.skeleton.dtos;

import at.qe.skeleton.model.PlaylistVisibility;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Data Transfer Object (DTO) for creating a new playlist.
 * <p>
 * This DTO contains the set of song IDs to include in the playlist,
 * the playlist's title, and its visibility status.
 * It is typically used to submit new playlist data via API requests.
 *
 * <p>Swagger/OpenAPI annotations are included for accurate API documentation.
 *
 * @param songs              A set of song IDs to be included in the playlist.
 * @param title              The title of the playlist.
 * @param playlistVisibility The visibility status of the playlist (e.g., public, private).
 */
public record PlaylistCreateDTO (
    @ArraySchema(schema = @Schema(implementation = Long.class))
    Set<Long> songs,
    String title,
    PlaylistVisibility playlistVisibility
) {}