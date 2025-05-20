package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a song.
 * <p>
 * Contains song details including its ID, associated playlists,
 * title, artist, and duration in seconds.
 *
 * @param id        The unique identifier of the song.
 * @param playlists The set of playlist IDs that include this song.
 * @param title     The title of the song.
 * @param artist    The artist of the song.
 * @param duration  The duration of the song in seconds.
 */
public record SongDTO (
        Long id,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> playlists,
        String title,
        String artist,
        int duration
) {}