package at.qe.skeleton.services;
/**
 * Enumeration representing playback actions that can be triggered on a cluster within the Groove-Trail-System.
 *
 * Defines the available control commands for managing playback behavior on clusters, including starting
 * playback for the default or alternative playlist, stopping playback, and skipping to the next song of the playlist.
 */

public enum PlaybackAction {
    START_DEFAULT,
    START_ALTERNATIVE,
    STOP,
    SKIP
}
