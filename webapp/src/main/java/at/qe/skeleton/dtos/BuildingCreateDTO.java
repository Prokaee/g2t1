package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) for creating a new building.
 * <p>
 * This record is used to encapsulate the data required to create a building.
 *
 * @param name the name of the building
 */
public record BuildingCreateDTO(
        String name
) {}