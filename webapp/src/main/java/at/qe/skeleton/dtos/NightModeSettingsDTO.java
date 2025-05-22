package at.qe.skeleton.dtos;

import java.time.LocalTime;

/**
 * Data Transfer Object (DTO) for night mode settings.
 * <p>
 * This DTO specifies the start and end times defining the night mode period.
 * It is typically used to configure time-based features such as dimming lights
 * or enabling quiet mode during specified hours.
 *
 * @param startTime The time when night mode starts (inclusive).
 * @param endTime   The time when night mode ends (exclusive).
 */
public record NightModeSettingsDTO (
        LocalTime startTime,
        LocalTime endTime
) {}