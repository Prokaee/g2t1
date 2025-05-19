package at.qe.skeleton.dtos;

public record PlaybackStateDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSong,
        Long currentPlaylist
) implements GrooveTrailDTO {
}
