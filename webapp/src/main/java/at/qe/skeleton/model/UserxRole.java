package at.qe.skeleton.model;

import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.security.core.GrantedAuthority;

import java.util.Comparator;

/**
 * Enumeration of available user roles within the Groove-Trail-System.
 *
 * Defines the roles SYSTEM_ADMIN, NET_ADMIN, and NET_USER, which are used to control
 * user permissions and access levels throughout the system.
 */

@Schema(description = "Enumeration of available user roles.", enumAsRef = true)
public enum UserxRole implements GrantedAuthority, Comparable<UserxRole> {
    SYSTEM_ADMIN,
    NET_ADMIN,
    NET_USER;

    @Override
    public String getAuthority() {
        return name();
    }
}