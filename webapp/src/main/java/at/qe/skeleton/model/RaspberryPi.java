package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
public class RaspberryPi implements Serializable, Persistable<Long> {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    static final String group = "g2t1";

    @OneToMany
    private Set<SensorStation> sensorStations = new HashSet<>();

    @ManyToOne
    private Cluster cluster;

    @Column
    private Long generateId;

    @Override
    public boolean isNew() {
        return false;
    }
}
