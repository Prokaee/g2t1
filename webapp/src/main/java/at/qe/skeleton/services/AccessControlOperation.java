package at.qe.skeleton.services;
/**
 * Enumeration representing different access control operations within the Groove-Trail-System.
 *
 * Defines the types of operations for which access permissions can be checked,
 * such as loading, updating, deleting objects, or loading via a Raspberry Pi device.
 */

public enum AccessControlOperation {
    LOAD,
    UPDATE,
    DELETE,
    LOAD_VIA_RASPBERRY
}
