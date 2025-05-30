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
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing a cluster in the Groove-Trail-System.
 *
 * A cluster is associated with a {@link Network}, contains multiple {@link RaspberryPi} devices and {@link Room}s,
 * and can be controlled by users with appropriate roles. It can also hold two playlists and store playback status.
 */
@Getter
@Setter
@Entity
public class Cluster extends AccessControl implements Persistable<Long>, Serializable, Comparable<Song>, Loggable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Playlist playlist1;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Playlist playlist2;

    private Boolean isPlaying;

    private Long currentSongId;

    private Long currentPlaylistId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Network network;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Userx createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Userx updatedBy;

    @OneToMany(mappedBy = "cluster", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<RaspberryPi> raspberryPis = new HashSet<>();

    @OneToMany(mappedBy = "cluster", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Room> rooms = new HashSet<>();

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
    public String toString() {
        return "Cluster{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof Cluster other)) return false;
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN) {
            Network network = this.getNetwork();
            if (!network.getUsers().contains(user)) {
                throw new SecurityException(String.format("User %s is not authorized to load this cluster", user.getUsername()));
            }
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        SecurityException e = new SecurityException(String.format("User %s is not authorized to manage this cluster", user.getUsername()));
        UserxRole role = getHighestRole(user);
        switch (role) {
            case SYSTEM_ADMIN:
                break;
            case NET_ADMIN:
                Network network = this.getNetwork();
                if (!network.getUsers().contains(user)) {
                    throw e;
                }
                break;
            default:
                throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN &&
                (role != UserxRole.NET_ADMIN || !this.getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this cluster", user.getUsername()));
        }
    }
}
