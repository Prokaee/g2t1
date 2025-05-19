package at.qe.skeleton.dtos;

import java.util.Map;

public record PlaybackStateFrontendDTO(
        Long clusterId,
        Boolean isPlaying,
        Long currentSongId,
        Long currentPlaylistId,
        String songName,
        String playlistName,
        Map<Long, String> failedRaspberryPies
        ) {}
