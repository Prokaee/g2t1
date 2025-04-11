package at.qe.skeleton.model;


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
public class Room implements Persistable<Long>, Serializable {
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

    @OneToMany(mappedBy = "room", orphanRemoval = true, cascade = CascadeType.REMOVE)
    Set<Speaker> speakers = new HashSet<>();

    @OneToMany(mappedBy = "room")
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
}
