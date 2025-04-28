package at.qe.skeleton.monitors.notifications;


import at.qe.skeleton.model.Network;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
public class NetworkNotification implements Notification<Network>, Serializable, Persistable<Long>, Comparable<NetworkNotification> {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    private LocalDateTime timestamp;

    private NotificationType notificationType;

    @Override
    public int compareTo(NetworkNotification o) {
        return 0;
    }

    @Override
    public Long getId() {
        return 0L;
    }

    @Override
    public boolean isNew() {
        return false;
    }
}
