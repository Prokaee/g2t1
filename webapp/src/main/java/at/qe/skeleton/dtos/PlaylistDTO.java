package at.qe.skeleton.dtos;

import at.qe.skeleton.model.PlaylistVisibility;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a playlist.
 * <p>
 * This DTO contains the playlist's unique identifier, the ID of the user who created it,
 * the set of song IDs included in the playlist, its title, and its visibility status.
 * It is typically used to transfer playlist data between application layers or in API responses.
 *
 * <p>Swagger/OpenAPI annotations provide detailed schema documentation.
 *
 * @param id                 The unique identifier of the playlist.
 * @param createdBy          The user ID who created the playlist.
 * @param Songs              The set of song IDs included in the playlist.
 * @param title              The title of the playlist.
 * @param playlistVisibility The visibility status of the playlist (e.g., public, private).
 */
public record PlaylistDTO (
    Long id,
    Long createdBy,
    @ArraySchema(schema = @Schema(implementation = Long.class))
    Set<Long> Songs,
    String title,
    PlaylistVisibility playlistVisibility
) {}