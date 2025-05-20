package at.qe.skeleton.dtos;

import java.util.Map;

/**
 * Data Transfer Object (DTO) representing the playback state for the frontend.
 * <p>
 * This DTO provides detailed information about the playback status within a cluster,
 * including current song and playlist info, as well as any Raspberry Pis that have failed.
 *
 * @param clusterId          The unique identifier of the cluster.
 * @param isPlaying          {@code true} if playback is currently active; {@code false} otherwise.
 * @param currentSongId      The ID of the currently playing song.
 * @param currentPlaylistId  The ID of the current playlist.
 * @param songName           The name of the currently playing song.
 * @param playlistName       The name of the current playlist.
 * @param failedRaspberryPies A map of Raspberry Pi IDs to error messages indicating devices that have failed during playback.
 */
public record PlaybackStateFrontendDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSongId,
        Long currentPlaylistId,
        String songName,
        String playlistName,
        Map<Long, String> failedRaspberryPies
        ) {}
