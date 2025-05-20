package at.qe.skeleton.repositories.notificationRepositories;

import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.repositories.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;

/**
 * Repository interface for managing EntityNotification entities.
 */
public interface EntityNotificationRepository extends AbstractRepository<EntityNotification, Long> {
    /**
     * Finds all EntityNotifications for a given Inbox, filtered by inboxKeys and with timestamp after a given time.
     *
     * @param inbox the Inbox to filter by
     * @param inboxKeys the set of inbox key IDs to filter by
     * @param timestamp the lower bound for the notification timestamp
     * @return a set of matching EntityNotifications
     */
    @Query("SELECT e FROM EntityNotification e JOIN e.inboxKeys k WHERE e.inbox = :inbox AND k IN :inboxKeys AND e.timestamp >= :timestamp")
    Set<EntityNotification> findAllByInboxAndInboxKeysContainsAndTimestampAfter(
            @Param("inbox") Inbox inbox,
            @Param("inboxKeys") Set<Long> inboxKeys,
            @Param("timestamp") LocalDateTime timestamp
    );

    /**
     * Finds all EntityNotifications for a given Inbox, filtered by inboxKeys and with timestamp between two times.
     *
     * @param inbox the Inbox to filter by
     * @param inboxKeys the set of inbox key IDs to filter by
     * @param timestampAfter the start of the timestamp range
     * @param timestampBefore the end of the timestamp range
     * @return a set of matching EntityNotifications
     */
    @Query("SELECT e FROM EntityNotification e JOIN e.inboxKeys k WHERE e.inbox = :inbox AND k IN :inboxKeys AND e.timestamp BETWEEN :timestampAfter AND :timestampBefore")
    Set<EntityNotification> findAllByInboxAndInboxKeysContainsAndTimestampBetween(Inbox inbox, Set<Long> inboxKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore);

    /**
     * Finds all EntityNotifications for a given Inbox with timestamp after a given time.
     *
     * @param inbox the Inbox to filter by
     * @param timestampAfter the lower bound for the notification timestamp
     * @return a set of matching EntityNotifications
     */
    Set<EntityNotification> findAllByInboxAndTimestampAfter(Inbox inbox, LocalDateTime timestampAfter);

    /**
     * Finds all EntityNotifications for a given Inbox with timestamp between two times.
     *
     * @param inbox the Inbox to filter by
     * @param timestampAfter the start of the timestamp range
     * @param timestampBefore the end of the timestamp range
     * @return a set of matching EntityNotifications
     */
    @Query("SELECT e FROM EntityNotification e WHERE e.inbox = :inbox AND e.timestamp BETWEEN :timestampAfter AND :timestampBefore")
    Set<EntityNotification> findAllByInboxAndTimestampBetween(
            @Param("inbox") Inbox inbox,
            @Param("timestampAfter") LocalDateTime timestampAfter,
            @Param("timestampBefore") LocalDateTime timestampBefore
    );

    /**
     * Checks if any EntityNotification exists with timestamp after a given time.
     *
     * @param timestampAfter the lower bound for the notification timestamp
     * @return true if such an EntityNotification exists, false otherwise
     */
    boolean existsByTimestampAfter(LocalDateTime timestampAfter);
}
