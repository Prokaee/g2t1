package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;

/**
 * Data Transfer Object (DTO) for eco mode settings.
 * <p>
 * This DTO contains a single configuration option: a timeout duration, which
 * defines how long the system should wait before activating eco mode.
 *
 * <p>The timeout is represented as a {@link java.time.Duration} in ISO-8601 format,
 * such as {@code PT30S} for 30 seconds or {@code P1DT2H} for 1 day and 2 hours.
 *
 * <p>Swagger annotations are included to document the expected format in API schemas.
 *
 * @param timeout The duration of inactivity before eco mode is triggered,
 *                formatted in ISO-8601 duration notation (e.g., "PT30S").
 */
public record EcoModeSettingsDTO (
        @Schema(
                name = "timeout",
                description = "Duration in ISO-8601 format (e.g., 'PT30S' for 30 seconds, 'P1DT2H' for 1 day 2 hours). " +
                        "P (Period) is mandatory. T separates days from time.",
                example = "PT30S"
        )
        Duration timeout
) {}