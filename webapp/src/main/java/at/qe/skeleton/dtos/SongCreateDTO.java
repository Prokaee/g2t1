package at.qe.skeleton.dtos;

public record SongCreateDTO(
        String title,
        String artist,
        int duration,
        byte[] songData
) {
}
