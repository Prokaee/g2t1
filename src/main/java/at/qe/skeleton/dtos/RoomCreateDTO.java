package at.qe.skeleton.dtos;

public record RoomCreateDTO(
        String name,
        Long building,
        Long cluster
) {
}
