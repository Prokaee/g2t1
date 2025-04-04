package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;

@Entity
@Getter
@Setter
public class RaspberryPi implements Serializable, Persistable<Long> {

    private static final long serialVersionUID = 1L;

    static final String group = "g2t1";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long generateId;

    @Override
    public boolean isNew() {
        return false;
    }
}
