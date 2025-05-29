package at.qe.skeleton.dtos;

import at.qe.skeleton.monitors.notifications.Inbox;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a notification related to a specific entity.
 * <p>
 * This DTO includes metadata such as subject, message body, timestamp, and information
 * about the target entity and related inbox contexts.
 * It is typically used for transferring notification data to clients.
 *
 * @param id         The unique identifier of the notification.
 * @param entityId   The ID of the entity this notification is associated with.
 * @param entityName The name of the entity this notification is associated with.
 * @param subject    The subject or title of the notification.
 * @param body       The detailed message body of the notification.
 * @param timestamp  The date and time when the notification was created.
 * @param inbox      The inbox context or category to which this notification belongs.
 * @param inboxKeys  A set of additional keys identifying target inboxes (e.g., users, groups).
 */
public record EntityNotificationDTO (
    Long id,

    Long entityId,
    String entityName,

    String subject,
    String body,
    LocalDateTime timestamp,

    Inbox inbox,
    Set<Long> inboxKeys
) {}