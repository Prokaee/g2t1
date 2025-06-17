package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
/**
 * Entity representing a Raspberry Pi device in the Groove-Trail-System.
 *
 * Each Raspberry Pi is uniquely identified by a generated hashed ID based on its database ID
 * and a fixed group string. It belongs to a {@link Cluster} and can have multiple associated {@link SensorStation}s.
 *
 * Access control for loading, managing, and creation operations is enforced based on the user's role
 * and network association with the cluster.
 */
@Entity
@Getter
@Setter
public class RaspberryPi extends GrooveTrailDevice {

    private static final long serialVersionUID = 1L;

    static final String Group = "g2t1";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long generateId;

    @Column
    private String ipAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Cluster cluster;

    @OneToMany(mappedBy = "raspberryPi", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    private Set<SensorStation> sensorStations = new HashSet<>();

    @PostPersist
    public void generateId() {
        if(id != null) {
            this.generateId = generateHashedId(Group + id);
        }
    }

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (!(o instanceof RaspberryPi other)) {
            return false;
        }
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public int hashCode() {
        if (this.getId() == null){
            return 0;
        }
        else {
            return this.getId().hashCode();
        }
    }

    @Override
    public String toString() {
        return "RaspberryPi{" +
                "id=" + id +
                ", generateId=" + generateId +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this raspberryPi", user.getUsername()));
        if(role != UserxRole.SYSTEM_ADMIN && !this.cluster.getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this raspberryPi", user.getUsername()));
        if(role == UserxRole.NET_USER || role == UserxRole.NET_ADMIN && !this.cluster.getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN && (role != UserxRole.NET_ADMIN || !this.cluster.getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this raspberryPi", user.getUsername()));
        }
    }
}
