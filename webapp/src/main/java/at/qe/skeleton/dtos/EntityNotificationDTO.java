package at.qe.skeleton.dtos;

import at.qe.skeleton.monitors.notifications.Inbox;

import java.time.LocalDateTime;
import java.util.Set;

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