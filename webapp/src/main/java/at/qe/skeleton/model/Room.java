package at.qe.skeleton.model;


import at.qe.skeleton.monitors.logger.Loggable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
/**
 * Entity representing a Room in the Groove-Trail-System.
 *
 * A Room belongs to a {@link Building} and optionally to a {@link Cluster}. It contains
 * multiple {@link Speaker} and {@link SensorStation} entities. The Room supports various
 * modes such as night mode, eco mode with cooldown, and timed playback.
 *
 * Access control is enforced to restrict loading, managing, and creation operations based
 * on the user's role and network association with the cluster.
 */

@Getter
@Setter
@Entity
public class Room extends AccessControl implements Persistable<Long>, Serializable, Loggable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;
    @Column
    private Boolean nightModeEnabled;
    @Column
    private LocalTime startTime;
    @Column
    private LocalTime endTime;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Building building;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Cluster cluster;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Speaker> speakers = new HashSet<>();

    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<SensorStation> sensorStations = new HashSet<>();

    @Column
    private boolean ecoModeEnabled;

    @Column
    private Duration ecoModeCooldown;

    @Column
    private boolean timedPlaybackEnabled;

    @Column
    private LocalTime timedPlaybackStart;

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public boolean equals(Object o) {
        if(o == null) {
            return false;
        }
        if(!(o instanceof Room other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this room", user.getUsername()));
        if(role != UserxRole.SYSTEM_ADMIN && !this.cluster.getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to manage this room", user.getUsername()));
        if(role == UserxRole.NET_USER || role == UserxRole.NET_ADMIN && !this.cluster.getNetwork().getUsers().contains(user) ) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN && (role != UserxRole.NET_ADMIN || !this.cluster.getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this room", user.getUsername()));
        }
    }
}