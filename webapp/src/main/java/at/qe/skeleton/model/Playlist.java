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
import java.util.*;

/**
 * Entity representing a playlist in the Groove-Trail-System.
 *
 * A playlist contains multiple songs and can have different visibility levels.
 * Access control depends on the playlist visibility and the user's role.
 */
@Getter
@Setter
@Entity
public class Playlist implements Persistable<Long>, Serializable, Comparable<Song>, Loggable , AccessControl{

    @Serial
    private static final long serialVersionUID = 1L;

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column
    private String title;

    @Enumerated(EnumType.STRING)
    private PlaylistVisibility visibility;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinTable(
            name = "playlist_songs",
            joinColumns = @JoinColumn(name = "playlist_id"),
            inverseJoinColumns = @JoinColumn(name = "song_id")
    )
    private Set<Song> songs = new HashSet<>();

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Userx createdBy;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Userx updatedBy;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "userx_favorized_playlists",
            joinColumns = @JoinColumn(name = "playlist_id"),
            inverseJoinColumns = @JoinColumn(name = "userx_id")
    )
    private Set<Userx> favorizedByUsers = new HashSet<>();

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
        if (!(obj instanceof Playlist other)) return false;
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Playlist{" +
                "id=" + id +
                ", title='" + title + '\'' +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this playlist", user.getUsername()));
        switch (this.visibility) {
            case PRIVATE:
                if (role != UserxRole.SYSTEM_ADMIN && this.createdBy != user) {
                    throw e;
                }
                break;
            case INTERN:
                if (role != UserxRole.SYSTEM_ADMIN) {
                    Set<Userx> authorized = new HashSet<>();
                    createdBy.getNetworks().forEach(network -> authorized.addAll(network.getUsers()));
                    if (!authorized.contains(user)) {
                        throw e;
                    }
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to manage this playlist", user.getUsername()));
        if (role != UserxRole.SYSTEM_ADMIN && createdBy != user) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN && role != UserxRole.NET_ADMIN && role != UserxRole.NET_USER) {
            throw new SecurityException(String.format("User %s is not authorized to create this playlist", user.getUsername()));
        }
    }

    @Override
    public void authorizeDeleteOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if (role != UserxRole.SYSTEM_ADMIN && this.createdBy != user) {
            throw new SecurityException(String.format("User %s is not authorized to delete this playlist", user.getUsername()));
        }
    }
}
