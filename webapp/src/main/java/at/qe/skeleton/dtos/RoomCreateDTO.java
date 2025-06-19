package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) for creating a new room.
 * <p>
 * Contains the name of the room, the ID of the building it belongs to,
 * and the ID of the cluster associated with the room.
 *
 * @param name     The name of the room.
 * @param building The ID of the building where the room is located.
 * @param cluster  The ID of the cluster associated with the room.
 */
public record RoomCreateDTO(
        String name,
        Long building,
        Long cluster
) {}