package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
public class Network implements Persistable<Long>, Serializable, Comparable<Song>{

    @Serial
    private static final long serialVersionUID = 1L;

    @GeneratedValue(strategy = GenerationType.AUTO)
    @Id
    private Long id;

    @Column()
    private String name;

    @ManyToOne
    private Userx createdBy;

    @ManyToOne
    private Userx updatedBy;

    @OneToMany
    private Set<Cluster> clusters = new HashSet<>();

    @ManyToMany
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
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Network other)) {
            return false;
        }
        return Objects.equals(this.getId(), other.getId());
    }
}
