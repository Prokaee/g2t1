package at.qe.skeleton.model;

import at.qe.skeleton.logger.Loggable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
public class SensorStation extends GrooveTrailDevice {
    static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long generateId;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Room room;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private RaspberryPi raspberryPi;

    @OneToMany(mappedBy = "sensorStation", fetch = FetchType.LAZY)
    private Set<Speaker> speakers;

    @PostPersist
    public void generateId() {
        if(!(raspberryPi.getGenerateId() == null)) {
             this.generateId = generateHashedId(raspberryPi.getGenerateId().toString() + this.id);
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

    @Override
    public String toString() {
        return "SensorStation{" +
                "id=" + id +
                ", generateId=" + generateId +
                '}';
    }

    @Override
    public void loadAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this sensorStation", user.getUsername()));
        if(role != UserxRole.SYSTEM_ADMIN && !this.getRaspberryPi().getCluster().getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void manageAccessControl(Userx user) {
        UserxRole role = getHighestRole(user);
        SecurityException e = new SecurityException(String.format("User %s is not authorized to load this sensorStation", user.getUsername()));
        if(role == UserxRole.NET_USER || role == UserxRole.NET_ADMIN && !this.getRaspberryPi().getCluster().getNetwork().getUsers().contains(user)) {
            throw e;
        }
    }

    @Override
    public void authorizeCreateOperation(Userx user) {
        UserxRole role = getHighestRole(user);
        if(role != UserxRole.SYSTEM_ADMIN && (role != UserxRole.NET_ADMIN || !this.raspberryPi.getCluster().getNetwork().getUsers().contains(user))) {
            throw new SecurityException(String.format("User %s is not authorized to create/delete this sensorStation", user.getUsername()));
        }
    }
}
