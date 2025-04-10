package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record TimedPlaybackDTO(
        LocalTime startTime
) {}