/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import {UserxRole} from "../generated-skeleton-api";


/**
 * Create a UserxRole array from a string array of roles
 * @param roles
 *
 * @returns UserxRole[]
 * @throws Error if an invalid role is provided
 */
export const createUserxRoleArrayFromStrings = (roles: string[]): UserxRole[] => {
    return roles.map(role => {
        switch (role) {
            case UserxRole.SYSTEM_ADMIN.valueOf():
                return UserxRole.SYSTEM_ADMIN;
            case UserxRole.NET_ADMIN.valueOf():
                return UserxRole.NET_ADMIN;
            case UserxRole.NET_USER.valueOf():
                return UserxRole.NET_USER;
            default:
                throw new Error(`Invalid role: ${role}`);
        }
    });
}

/**
 * Beautify a role to a human readable string
 * @param role
 *
 * @returns string
 */
export const beautifyRole = (role: UserxRole) => {
    switch (role) {
        case UserxRole.SYSTEM_ADMIN:
            return "System Admin";
        case UserxRole.NET_ADMIN:
            return "Network Admin";
        case UserxRole.NET_USER:
            return "User";
        default:
            return "Unknown";
    }
}