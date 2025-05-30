package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
/**
 * Entity representing a SensorStation device within the Groove-Trail-System.
 *
 * A SensorStation is associated with a RaspberryPi and optionally assigned to a Room.
 * It manages a set of Speakers and is uniquely identified by a generated hashed ID
 * based on the RaspberryPi's generated ID and its own database ID.
 *
 * Access control for loading, managing, and creation operations is based on the user's role
 * and their membership in the associated Network of the RaspberryPi's Cluster.
 */

@Getter
@Setter
@Entity
public class SensorStation extends GrooveTrailDevice {
    static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long generateId;

    @ManyToOne
    private Room room;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private RaspberryPi raspberryPi;

    @OneToMany(mappedBy = "sensorStation", fetch = FetchType.LAZY)
    private Set<Speaker> speakers = new HashSet<>();

    @PostPersist
    public void generateId() {
        if(!(raspberryPi.getGenerateId() == null)) {
             this.generateId = generateHashedId(raspberryPi.getGenerateId().toString() + this.id);
        }
    }


    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == null) {
            return false;
        }
        if(!(obj instanceof SensorStation other)) {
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
        return "SensorStation{" +
                "id=" + id +
                ", generateId=" + generateId +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this sensorStation", user.getUsername()));
        if(role != UserxRole.SYSTEM_ADMIN && !this.getRaspberryPi().getCluster().getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this sensorStation", user.getUsername()));
        if(role == UserxRole.NET_USER || role == UserxRole.NET_ADMIN && !this.getRaspberryPi().getCluster().getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN && (role != UserxRole.NET_ADMIN || !this.raspberryPi.getCluster().getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this sensorStation", user.getUsername()));
        }
    }
}
