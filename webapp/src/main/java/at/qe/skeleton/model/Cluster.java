package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
public class Cluster implements Persistable<Long>, Serializable, Comparable<Song>{

    @Serial
    private static final long serialVersionUID = 1L;

    @GeneratedValue(strategy = GenerationType.AUTO)
    @Id
    private Long id;

    @Column()
    private String name;

    private LocalTime timedPlaybackStart;

    @ManyToOne
    private Playlist playlist1;

    @ManyToOne
    private Playlist playlist2;

    @ManyToOne
    private Network network;

    @ManyToOne
    private Userx createdBy;

    @ManyToOne
    private Userx updatedBy;

    @OneToMany(mappedBy = "cluster")
    private Set<RaspberryPi> raspberryPis = new HashSet<>();

    @OneToMany(mappedBy = "cluster")
    private Set<Room> rooms = new HashSet<>();

    private boolean ecoModeEnabled;
    private boolean timedPlaybackEnabled;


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
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Cluster other)) {
            return false;
        }
        return Objects.equals(this.getId(), other.getId());
    }
}
