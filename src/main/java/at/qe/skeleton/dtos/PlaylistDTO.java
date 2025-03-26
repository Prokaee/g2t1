package at.qe.skeleton.dtos;

import at.qe.skeleton.model.PlaylistVisibility;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record PlaylistDTO (
    Long id,
    Long createdBy,
    @ArraySchema(schema = @Schema(implementation = PlaylistDTO.class))
    Set<Long> Songs,
    String title,
    PlaylistVisibility playlistVisibility
) {}