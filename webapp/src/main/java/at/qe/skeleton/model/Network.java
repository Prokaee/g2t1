package at.qe.skeleton.model;

import at.qe.skeleton.monitors.logger.Loggable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing a network in the Groove-Trail-System.
 *
 * A network groups users and clusters, and enforces access control
 * for management operations. Networks are administered by {@link Userx}
 * instances with appropriate roles.
 */
@Getter
@Setter
@Entity
public class Network implements Persistable<Long>, Serializable, Comparable<Song>, Loggable, AccessControl {

    @Serial
    private static final long serialVersionUID = 1L;

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column
    private String name;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Userx createdBy;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Userx updatedBy;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "Network_User",
            joinColumns = @JoinColumn(name = "network_id"),
            inverseJoinColumns = @JoinColumn(name = "userx_id")
    )
    private Set<Userx> users = new HashSet<>();

    @Override
    public int compareTo(Song o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 59 * hash + Objects.hashCode(this.getId());
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof Network other)) return false;
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Network{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this network", user.getUsername()));
        if (role != UserxRole.SYSTEM_ADMIN && !this.getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to manage this network", user.getUsername()));
        switch (role) {
            case SYSTEM_ADMIN:
                break;
            case NET_ADMIN:
                if (!this.getUsers().contains(user)) {
                    throw e;
                }
                break;
            default: throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this network", user.getUsername()));
        }
    }
}
