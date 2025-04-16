package at.qe.skeleton.model;


import at.qe.skeleton.logger.Loggable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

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
    Boolean nightModeEnabled;
    @Column
    LocalTime startTime;
    @Column
    LocalTime endTime;

    @ManyToOne(optional = false)
    Building building;

    @ManyToOne
    Cluster cluster;

    @OneToMany(mappedBy = "room", orphanRemoval = true, cascade = CascadeType.REMOVE, fetch = FetchType.EAGER)
    Set<Speaker> speakers = new HashSet<>();

    @OneToMany(mappedBy = "room", fetch = FetchType.EAGER)
    Set<SensorStation> sensorStations = new HashSet<>();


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
}