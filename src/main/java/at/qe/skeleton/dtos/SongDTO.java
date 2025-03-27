package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record SongDTO (
        Long id,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        List<Long> playlists,
        String title,
        String artist
) {}
