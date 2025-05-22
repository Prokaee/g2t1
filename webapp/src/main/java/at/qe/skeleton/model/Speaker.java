package at.qe.skeleton.model;

import at.qe.skeleton.monitors.logger.Loggable;
import at.qe.skeleton.model.listener.SpeakerListener;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.Objects;
/**
 * Entity representing a Speaker within the Groove-Trail-System.
 *
 * A Speaker is associated with a Room (mandatory) and optionally with a SensorStation.
 * It extends AccessControl to enforce security policies based on user roles.
 */

@Getter
@Setter
@Entity
@EntityListeners(SpeakerListener.class)
public class Speaker extends AccessControl implements Serializable, Persistable<Long>, Loggable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Room room;

    @ManyToOne(optional = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private SensorStation sensorStation;

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == null) {
            return false;
        }
        if(!(obj instanceof Speaker other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }

    @Override
    public String toString() {
        return "Speaker{" +
                "id=" + id +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this speaker", user.getUsername()));
        if(role != UserxRole.SYSTEM_ADMIN && !this.getRoom().getCluster().getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to manage this speaker", user.getUsername()));
        if(role == UserxRole.NET_USER || role == UserxRole.NET_ADMIN && !this.getRoom().getCluster().getNetwork().getUsers().contains(user) ) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN && (role != UserxRole.NET_ADMIN || !this.getRoom().getCluster().getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create this speaker", user.getUsername()));
        }
    }
}
