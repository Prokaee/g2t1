package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record NightModeSettingsDTO (
        LocalTime startTime,
        LocalTime endTime
) {}