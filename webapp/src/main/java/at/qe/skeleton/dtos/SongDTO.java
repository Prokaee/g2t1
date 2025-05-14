package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;

public record SongDTO (
        Long id,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> playlists,
        String title,
        String artist,
        int duration
) {}