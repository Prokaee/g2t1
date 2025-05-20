package at.qe.skeleton.dtos;

import java.time.LocalTime;

/**
 * Data Transfer Object (DTO) representing timed playback settings.
 * <p>
 * Contains the start time for timed playback.
 *
 * @param startTime The start time of the timed playback.
 */
public record TimedPlaybackDTO(
        LocalTime startTime
) {}