package at.qe.skeleton.monitors.notifications;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.domain.Persistable;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class EntityNotification implements Notification, Persistable<Long>, Serializable, Comparable<EntityNotification> {
    public static final Long MATCH_ANY_KEY = -1L;

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long responsibleUserId;

    @Column
    private Long entityId;
    @Column
    private String entityName;

    @Column
    private String subject;

    @Column(length = 1024)
    private String body;

    @Column(precision = 3)
    @CreationTimestamp
    private LocalDateTime timestamp;

    @Column
    @Enumerated(value = EnumType.STRING)
    private Inbox inbox;

    @Column(name = "inbox_key")
    @ElementCollection
    @CollectionTable(
            name = "entity_notification_inbox_keys",
            joinColumns = @JoinColumn(name = "notification_id")
    )
    private Set<Long> inboxKeys = new HashSet<>();

    public EntityNotification(String subject, String entityName, Inbox inbox) {
        this.timestamp = LocalDateTime.now();
        this.subject = subject;
        this.entityName = entityName;
        this.inbox = inbox;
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
