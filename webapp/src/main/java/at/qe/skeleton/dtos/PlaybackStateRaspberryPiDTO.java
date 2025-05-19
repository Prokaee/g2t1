package at.qe.skeleton.dtos;

public record PlaybackStateRaspberryPiDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSong,
        Long currentPlaylist
) implements GrooveTrailDTO {
}
