package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) representing the playback state for a Raspberry Pi device.
 * <p>
 * This DTO provides the current playback status and identifiers for the playing song and playlist
 * within a specific cluster.
 *
 * @param clusterId       The unique identifier of the cluster this Raspberry Pi belongs to.
 * @param isPlaying       {@code true} if playback is currently active; {@code false} otherwise.
 * @param currentSong     The ID of the currently playing song.
 * @param currentPlaylist The ID of the current playlist.
 */
public record PlaybackStateRaspberryPiDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSong,
        Long currentPlaylist
) implements GrooveTrailDTO {
}
