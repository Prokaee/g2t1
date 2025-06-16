package at.qe.skeleton.model;

import java.util.Comparator;
import java.util.Optional;

/**
 * Abstract class representing access control functionality for a user.
 *
 * Subclasses should implement specific logic for managing access permissions
 * and authorizations for different operations.
 */
public interface AccessControl {
    /**
     * Grants access to view the object for the specified user.
     *
     * @param user the user to check view permissions for
     */
    public abstract void loadAccessControl(Userx user);

    /**
     * Grants access to modify the object for the specified user.
     *
     * @param user the user to check modify permissions for
     */
    public abstract void manageAccessControl(Userx user);


    /**
     * Authorizes the user to create an instance of the object.
     *
     * @param user the user to authorize for creation
     */
    public abstract void authorizeCreateOperation(Userx user);

    /**
     * Authorizes the user to delete the object.
     *
     * Delegates to {@link #authorizeCreateOperation(Userx)} by default.
     *
     * @param user the user to authorize for deletion
     */
    public default void authorizeDeleteOperation(Userx user){
        authorizeCreateOperation(user);
    }

    /**
     * Returns the most privileged role assigned to the given user.
     *
     * @param user the user whose roles are evaluated
     * @return the highest (most privileged) user role
     */
    public default UserxRole getHighestRole(Userx user) {
        Optional<UserxRole> highestRole = user.getRoles().stream().min(Comparator.comparingInt(UserxRole::ordinal));
        if(highestRole.isEmpty()){
            throw new SecurityException("User has no roles assigned!");
        }
        return highestRole.get();
    }
}
