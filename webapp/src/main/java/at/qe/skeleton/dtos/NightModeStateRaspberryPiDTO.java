package at.qe.skeleton.dtos;

/**
 * Data Transfer Object (DTO) representing the night mode activation state for a Raspberry Pi device.
 * <p>
 * This DTO indicates whether night mode is currently active on the Raspberry Pi.
 *
 * @param isNightModeActive {@code true} if night mode is active; {@code false} otherwise.
 */
public record NightModeStateRaspberryPiDTO(
        Boolean isNightModeActive) implements GrooveTrailDTO {
}
