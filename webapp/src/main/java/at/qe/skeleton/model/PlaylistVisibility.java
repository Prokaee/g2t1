package at.qe.skeleton.model;
/**
 * Enum representing the visibility levels of a Playlist in the Groove-Trail-System.
 *
 * - PRIVATE: Only accessible by the creator and system administrators.
 * - INTERN: Accessible by users within the creator's networks.
 * - PUBLIC: Accessible by all users without restriction.
 */

public enum PlaylistVisibility {
    PRIVATE,
    INTERN,
    PUBLIC
}
