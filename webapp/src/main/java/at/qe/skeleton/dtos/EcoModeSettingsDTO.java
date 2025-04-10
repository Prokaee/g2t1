package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;

public record EcoModeSettingsDTO (
        @Schema(
                name = "timeout",
                description = "Duration in ISO-8601 format (e.g., 'PT30S' for 30 seconds, 'P1DT2H' for 1 day 2 hours). " +
                        "P (Period) is mandatory. T separates days from time.",
                example = "PT30S"
        )
        Duration timeout
) {}