package at.qe.skeleton.repositories.notificationRepositories;

import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.repositories.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;

public interface EntityNotificationRepository extends AbstractRepository<EntityNotification, Long> {
    @Query("SELECT e FROM EntityNotification e JOIN e.inboxKeys k WHERE e.inbox = :inbox AND k IN :inboxKeys")
    Set<EntityNotification> findAllByInboxAndInboxKeysContains(
            @Param("inbox") Inbox inbox,
            @Param("inboxKeys") Set<Long> inboxKeys
    );

    @Query("SELECT e FROM EntityNotification e JOIN e.inboxKeys k WHERE e.inbox = :inbox AND k IN :inboxKeys AND e.timestamp >= :timestamp")
    Set<EntityNotification> findAllByInboxAndInboxKeysContainsAndTimestampAfter(
            @Param("inbox") Inbox inbox,
            @Param("inboxKeys") Set<Long> inboxKeys,
            @Param("timestamp") LocalDateTime timestamp
    );

    @Query("SELECT e FROM EntityNotification e JOIN e.inboxKeys k WHERE e.inbox = :inbox AND k IN :inboxKeys AND e.timestamp BETWEEN :timestampAfter AND :timestampBefore")
    Set<EntityNotification> findAllByInboxAndInboxKeysContainsAndTimestampBetween(Inbox inbox, Set<Long> inboxKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore);

    Set<EntityNotification> findAllByInboxAndTimestampAfter(Inbox inbox, LocalDateTime timestampAfter);

    @Query("SELECT e FROM EntityNotification e WHERE e.inbox = :inbox AND e.timestamp BETWEEN :timestampAfter AND :timestampBefore")
    Set<EntityNotification> findAllByInboxAndTimestampBetween(
            @Param("inbox") Inbox inbox,
            @Param("timestampAfter") LocalDateTime timestampAfter,
            @Param("timestampBefore") LocalDateTime timestampBefore
    );

    boolean existsByTimestampAfter(LocalDateTime timestampAfter);
}
