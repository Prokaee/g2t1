package at.qe.skeleton.repositories.notificationRepositories;

import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.repositories.AbstractRepository;

import java.time.LocalDateTime;
import java.util.Set;

public interface EntityNotificationRepository extends AbstractRepository<EntityNotification, Long> {
    Set<EntityNotification> findAllByInboxAndInboxKeysContains(Inbox inbox, Set<Long> inboxKeys);
    Set<EntityNotification> findAllByInboxAndInboxKeysContainsAndTimestamp(Inbox inbox, Set<Long> inboxKeys, LocalDateTime timestamp);
}
