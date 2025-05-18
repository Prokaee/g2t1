package at.qe.skeleton.dtos;

public record PlaybackStateFrontendDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSongId,
        Long currentPlaylistId,
        String songName,
        String playlistName
        ) {}
