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
 * Entity representing a Song within the Groove-Trail-System.
 *
 * A Song contains metadata such as title, artist, duration (in seconds), and binary song data.
 * It is associated with multiple Playlists via a many-to-many relationship.
 */

@Getter
@Setter
@Entity
public class Song implements Persistable<Long>, Serializable, Comparable<Song>, Loggable, AccessControl {

    @Serial
    private static final long serialVersionUID = 1L;

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "song_id")
    private Long id;

    @Column()
    private String title;

    @Column()
    private String artist;

    @Column()
    private String songDataPath;

    @Column()
    private int seconds;

    @ManyToMany(mappedBy = "songs", fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Set<Playlist> playlists = new HashSet<>();

    @Override
    public int compareTo(Song o) {
        return this.id.compareTo(o.id);
    }

    @Override
    public Long getId() {
        return id;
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
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Song other)) {
            return false;
        }
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Song{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", artist='" + artist + '\'' +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        //anyone can load songs
    }

    @Override
    public void manageAccessControl(Userx user) {
        //anyone can add songs towards playlists
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN){
            throw new SecurityException("User %s us not allowed to create/delete this song");
        }
    }
}
