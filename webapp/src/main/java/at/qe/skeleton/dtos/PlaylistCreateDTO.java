package at.qe.skeleton.dtos;

import at.qe.skeleton.model.PlaylistVisibility;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record PlaylistCreateDTO (
    @ArraySchema(schema = @Schema(implementation = Long.class))
    Set<Long> songs,
    String title,
    PlaylistVisibility playlistVisibility
) {}