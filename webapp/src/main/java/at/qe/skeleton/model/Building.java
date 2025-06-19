package at.qe.skeleton.model;

import at.qe.skeleton.monitors.logger.Loggable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Entity representing a building in the Groove-Trail-System.
 *
 * A building aggregates multiple {@link Room} entities, which are organized through {@link Cluster} and {@link Network}
 * relationships to enable access control. Buildings can only be modified or created by users with the {@link UserxRole#SYSTEM_ADMIN}
 * role. Users from a related network may be allowed to view a building depending on their association with the Groove-Trail-System.
 */
@Setter
@Getter
@Entity
public class Building  implements Persistable<Long>, Serializable, Loggable, AccessControl {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "building", cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<Room> rooms = new HashSet<>();

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(obj)) return false;
        Building other = (Building) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public String toString() {
        return "Building{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN) {
            Set<Room> assignedRooms = this.getRooms();
            Set<Cluster> clusters = assignedRooms.stream().map(Room::getCluster).collect(Collectors.toSet());
            Set<Network> networks = clusters.stream().map(Cluster::getNetwork).collect(Collectors.toSet());
            Set<Userx> users = new HashSet<>();
            networks.forEach(network -> users.addAll(network.getUsers()));
            if (!users.contains(user)) {
                throw new SecurityException(String.format("User %s is not authorized to load this building", user.getUsername()));
            }
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        if (getHighestRole(user) != UserxRole.SYSTEM_ADMIN) {
            throw new SecurityException(String.format("User %s is not authorized to manage this building", user.getUsername()));
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this building", user.getUsername()));
        }
    }
}
