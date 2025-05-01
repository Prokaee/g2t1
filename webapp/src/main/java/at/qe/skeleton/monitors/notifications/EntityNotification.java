package at.qe.skeleton.monitors.notifications;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class EntityNotification implements Notification, Persistable<Long>, Serializable, Comparable<EntityNotification> {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long entityId;
    private String entityName;

    private String subject;

    @Column(length = 1024)
    private String body;

    @Column(precision = 3)
    @CreationTimestamp
    private LocalDateTime timestamp;

    @ElementCollection(targetClass = NotificationVisibility.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "Notification_Notification_Visibility")
    @Enumerated(EnumType.STRING)
    private Set<NotificationVisibility> visibility = new HashSet<>();


    public EntityNotification(Long entityId, String subject, String entityName, Set<NotificationVisibility> visibility) {
        this.entityId = entityId;
        this.timestamp = LocalDateTime.now();
        this.subject = subject;
        this.entityName = entityName;
        this.visibility.addAll(visibility);
    }

    @Override
    public int compareTo(EntityNotification o) {
        return timestamp.compareTo(o.timestamp);
    }

    @Override
    public boolean isNew() {
        return null == id;
    }
}
