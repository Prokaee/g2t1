package at.qe.skeleton.model;

import java.util.Comparator;

public abstract class AccessControl {
    public abstract void loadAccessControl(Userx user);

    public abstract void manageAccessControl(Userx user);

    public UserxRole getHighestRole(Userx user) {
        return user.getRoles().stream().min(Comparator.comparingInt(UserxRole::ordinal)).get();
    }
}
