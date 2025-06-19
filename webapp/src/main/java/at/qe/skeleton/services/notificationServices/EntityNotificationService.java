package at.qe.skeleton.services.notificationServices;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.repositories.notificationRepositories.EntityNotificationRepository;
import at.qe.skeleton.services.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for managing entity notifications.
 */
@Service
public class EntityNotificationService {
    private final EntityNotificationRepository entityNotificationRepository;
    private final CommonService commonService;
    private final UserxRepository userxRepository;

    @Autowired
    public EntityNotificationService(EntityNotificationRepository entityNotificationRepository, CommonService commonService, UserxRepository userxRepository) {
        this.entityNotificationRepository = entityNotificationRepository;
        this.commonService = commonService;
        this.userxRepository = userxRepository;
    }

    /**
     * Saves a new entity notification.
     *
     * @param entityNotification the notification to save
     * @return the saved notification
     * @throws IllegalArgumentException if the notification is null
     */
    public EntityNotification save(EntityNotification entityNotification) {
        if (entityNotification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        entityNotification.setId(null);
        entityNotification.setResponsibleUserId(commonService.getAuthenticatedUser().getId());
        entityNotificationRepository.save(entityNotification);
        return entityNotification;
    }

    public EntityNotification save(EntityNotification entityNotification, Long responsibleUserId) {
        if (entityNotification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        entityNotification.setId(null);
        entityNotification.setResponsibleUserId(responsibleUserId);
        entityNotificationRepository.save(entityNotification);
        return entityNotification;
    }

    /**
     * Checks if there are any new notifications since the user's last check.
     *
     * @return true if new notifications exist, false otherwise
     */
    public boolean existsNewNotification() {
        Userx user = commonService.getAuthenticatedUser();
        if (user != null && user.getLastCheckedNotifications() != null) {
            return entityNotificationRepository.existsByTimestampAfter(user.getLastCheckedNotifications());
        }
        return false;
    }

    /**
     * Fetches new notifications for the authenticated user since their last check.
     *
     * @return a set of new entity notifications
     */
    public Set<EntityNotification> fetchNewInboxes() {
        LocalDateTime now = LocalDateTime.now();
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return new HashSet<>();
        }
        Set<UserxRole> roles = user.getRoles();
        Set<EntityNotification> notifications = new HashSet<>();
        LocalDateTime lastChecked = user.getLastCheckedNotifications();

        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            notifications.addAll(fetchNetworkInboxByTimestampAfter(lastChecked));
            notifications.addAll(fetchNetworkAdministrationInboxByTimestampAfter(lastChecked));
            notifications.addAll(fetchPersonalInboxByTimestampAfter(lastChecked));
        } else {

            Set<Long> baseKeys = new HashSet<>(Set.of(-1L));
            Set<Long> networkKeys = new HashSet<>(baseKeys);
            networkKeys.addAll(user.getNetworks().stream()
                    .map(Network::getId)
                    .collect(Collectors.toSet()));

            Set<Long> personalKeys = new HashSet<>(baseKeys);
            if (user.getId() != null) {
                personalKeys.add(user.getId());
            }

            if (roles.contains(UserxRole.NET_ADMIN)) {
                notifications.addAll(fetchNewNetworkAdministrationInboxByKeys(networkKeys, lastChecked));
            }
            notifications.addAll(fetchNewNetworkInboxByKeys(networkKeys, lastChecked));
            notifications.addAll(fetchNewPersonalInboxByKeys(personalKeys, lastChecked));

        }

        user.setLastCheckedNotifications(now);
        userxRepository.save(user);
        return notifications;
    }

    /**
     * Fetches notifications for the authenticated user between two timestamps.
     *
     * @param from start timestamp (inclusive)
     * @param to end timestamp (inclusive)
     * @return a set of entity notifications within the time range
     */
    public Set<EntityNotification> fetchInboxesBetween(LocalDateTime from, LocalDateTime to) {
        LocalDateTime now = LocalDateTime.now();
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return new HashSet<>();
        }
        Set<UserxRole> roles = user.getRoles();
        Set<EntityNotification> notifications = new HashSet<>();

        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            notifications.addAll(fetchNetworkInboxByTimestampBetween(from, to));
            notifications.addAll(fetchNetworkAdministrationInboxByTimestampBetween(from, to));
            notifications.addAll(fetchPersonalInboxByTimestampBetween(from, to));
        } else {

            Set<Long> baseKeys = new HashSet<>(Set.of(-1L));
            Set<Long> networkKeys = new HashSet<>(baseKeys);
            networkKeys.addAll(user.getNetworks().stream()
                    .map(Network::getId)
                    .collect(Collectors.toSet()));

            Set<Long> personalKeys = new HashSet<>(baseKeys);
            if (user.getId() != null) {
                personalKeys.add(user.getId());
            }

            if (roles.contains(UserxRole.NET_ADMIN)) {
                notifications.addAll(fetchNetworkAdministrationInboxByKeysAndTimestampBetween(networkKeys, from, to));
            }
            notifications.addAll(fetchNetworkInboxByKeysAndTimestampBetween(networkKeys, from, to));
            notifications.addAll(fetchPersonalInboxByKeysAndTimestampBetween(personalKeys, from, to));

        }

        user.setLastCheckedNotifications(now);
        userxRepository.save(user);
        return notifications;
    }

    /**
     * Fetches new personal inbox notifications by keys and timestamp.
     *
     * @param personalKeys keys for personal inbox
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNewPersonalInboxByKeys(Set<Long> personalKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.PERSONAL, personalKeys, timestamp);
    }

    /**
     * Fetches new network administration inbox notifications by keys and timestamp.
     *
     * @param networkKeys keys for network admin inbox
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNewNetworkAdministrationInboxByKeys(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK_ADMINISTRATION, networkKeys, timestamp);
    }

    /**
     * Fetches new network inbox notifications by keys and timestamp.
     *
     * @param networkKeys keys for network inbox
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNewNetworkInboxByKeys(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK, networkKeys, timestamp);
    }

    /**
     * Finds all new notifications by inbox, keys, and timestamp.
     *
     * @param inbox the inbox type
     * @param keys keys related to the inbox
     * @param timestamp the timestamp to compare
     * @return set of matching entity notifications
     */
    public Set<EntityNotification> findAllNewByInboxAndKey(Inbox inbox, Set<Long> keys, LocalDateTime timestamp) {
        if (inbox == null || keys == null || keys.isEmpty() || timestamp == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContainsAndTimestampAfter(inbox, keys, timestamp);
    }

    /**
     * Fetches personal inbox notifications by keys and timestamp range.
     *
     * @param personalKeys keys for personal inbox
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchPersonalInboxByKeysAndTimestampBetween(Set<Long> personalKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.PERSONAL, personalKeys, timestampAfter, timestampBefore);
    }

    /**
     * Fetches network administration inbox notifications by keys and timestamp range.
     *
     * @param networkKeys keys for network admin inbox
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkAdministrationInboxByKeysAndTimestampBetween(Set<Long> networkKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, networkKeys, timestampAfter, timestampBefore);
    }

    /**
     * Fetches network inbox notifications by keys and timestamp range.
     *
     * @param networkKeys keys for network inbox
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkInboxByKeysAndTimestampBetween(Set<Long> networkKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK, networkKeys, timestampAfter, timestampBefore);
    }

    /**
     * Finds all notifications by inbox, keys, and timestamp range.
     *
     * @param inbox the inbox type
     * @param keys keys related to the inbox
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    public Set<EntityNotification> findAllByInboxAndKeyAndTimestampBetween(Inbox inbox, Set<Long> keys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        if (inbox == null || keys == null || keys.isEmpty() || timestampAfter == null || timestampBefore == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContainsAndTimestampBetween(inbox, keys, timestampAfter, timestampBefore);
    }

    /**
     * Fetches network inbox notifications after a timestamp.
     *
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.NETWORK, timestamp);
    }

    /**
     * Fetches network administration inbox notifications after a timestamp.
     *
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkAdministrationInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.NETWORK_ADMINISTRATION, timestamp);
    }

    /**
     * Fetches personal inbox notifications after a timestamp.
     *
     * @param timestamp timestamp to compare
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchPersonalInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.PERSONAL, timestamp);
    }

    /**
     * Finds all new notifications by inbox and timestamp.
     *
     * @param inbox the inbox type
     * @param timestamp the timestamp to compare
     * @return set of matching entity notifications
     */
    public Set<EntityNotification> findAllNewByInbox(Inbox inbox, LocalDateTime timestamp) {
        if (inbox == null || timestamp == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndTimestampAfter(inbox, timestamp);
    }

    /**
     * Fetches network inbox notifications between two timestamps.
     *
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.NETWORK, timestampAfter, timestampBefore);
    }

    /**
     * Fetches network administration inbox notifications between two timestamps.
     *
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchNetworkAdministrationInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, timestampAfter, timestampBefore);
    }

    /**
     * Fetches personal inbox notifications between two timestamps.
     *
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    private Set<EntityNotification> fetchPersonalInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.PERSONAL, timestampAfter, timestampBefore);
    }

    /**
     * Finds all notifications by inbox and timestamp range.
     *
     * @param inbox the inbox type
     * @param timestampAfter start timestamp (inclusive)
     * @param timestampBefore end timestamp (inclusive)
     * @return set of matching entity notifications
     */
    public Set<EntityNotification> findAllByInboxAndTimestampBetween(Inbox inbox, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        if (inbox == null || timestampAfter == null || timestampBefore == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndTimestampBetween(inbox, timestampAfter, timestampBefore);
    }
}
