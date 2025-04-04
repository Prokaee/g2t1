package at.qe.skeleton.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

@Getter
@Setter
@Entity
public class SensorStation implements Serializable , Persistable<Long> {
    static final long serialVersionUID = 1L;

    static final String group = "g2t1";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long generateId;

    @ManyToOne(optional = false)
    private Room room;

    @ManyToOne
    private RaspberryPi raspberryPi;

    @PostPersist
    public void generateId() {
        if(!(id == null)) {
            this.generateId = generateHashedId(group + id);
        }
    }

    private long generateHashedId(String input){
        try{
            MessageDigest md = MessageDigest.getInstance("MD5");

            byte[] hashBytes = md.digest(input.getBytes());
            long result = 0;
            for (int i = 0; i < 8; i++) {
                result = (result << 8) | (hashBytes[i] & 0xFF); // Shift and combine bytes
            }
            return result;
        }
        catch(NoSuchAlgorithmException e){
            throw new RuntimeException("HashAlgorithm not found",e);
        }
    }

    @Override
    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == null) {
            return false;
        }
        if(!(obj instanceof SensorStation other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }
}
