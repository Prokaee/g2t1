package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.Set;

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