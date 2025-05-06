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

    public EntityNotification save(EntityNotification entityNotification) {
        if (entityNotification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        entityNotification.setId(null);
        entityNotificationRepository.save(entityNotification);
        return entityNotification;
    }

    public boolean existsNewNotification() {
        Userx user = commonService.getAuthenticatedUser();
        if (user != null && user.getLastCheckedNotifications() != null) {
            return entityNotificationRepository.existsByTimestampAfter(user.getLastCheckedNotifications());
        }
        return false;
    }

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

    private Set<EntityNotification> fetchNewPersonalInboxByKeys(Set<Long> personalKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.PERSONAL, personalKeys, timestamp);
    }

    private Set<EntityNotification> fetchNewNetworkAdministrationInboxByKeys(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK_ADMINISTRATION, networkKeys, timestamp);
    }

    private Set<EntityNotification> fetchNewNetworkInboxByKeys(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK, networkKeys, timestamp);
    }

    public Set<EntityNotification> findAllNewByInboxAndKey(Inbox inbox, Set<Long> keys, LocalDateTime timestamp) {
        if (inbox == null || keys == null || keys.isEmpty() || timestamp == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContainsAndTimestampAfter(inbox, keys, timestamp);
    }

    private Set<EntityNotification> fetchPersonalInboxByKeysAndTimestampBetween(Set<Long> personalKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.PERSONAL, personalKeys, timestampAfter, timestampBefore);
    }

    private Set<EntityNotification> fetchNetworkAdministrationInboxByKeysAndTimestampBetween(Set<Long> networkKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, networkKeys, timestampAfter, timestampBefore);
    }

    private Set<EntityNotification> fetchNetworkInboxByKeysAndTimestampBetween(Set<Long> networkKeys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK, networkKeys, timestampAfter, timestampBefore);
    }

    public Set<EntityNotification> findAllByInboxAndKeyAndTimestampBetween(Inbox inbox, Set<Long> keys, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        if (inbox == null || keys == null || keys.isEmpty() || timestampAfter == null || timestampBefore == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContainsAndTimestampBetween(inbox, keys, timestampAfter, timestampBefore);
    }

    private Set<EntityNotification> fetchNetworkInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.NETWORK, timestamp);
    }

    private Set<EntityNotification> fetchNetworkAdministrationInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.NETWORK_ADMINISTRATION, timestamp);
    }

    private Set<EntityNotification> fetchPersonalInboxByTimestampAfter(LocalDateTime timestamp) {
        return findAllNewByInbox(Inbox.PERSONAL, timestamp);
    }

    public Set<EntityNotification> findAllNewByInbox(Inbox inbox, LocalDateTime timestamp) {
        if (inbox == null || timestamp == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndTimestampAfter(inbox, timestamp);
    }

    private Set<EntityNotification> fetchNetworkInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.NETWORK, timestampAfter, timestampBefore);
    }

    private Set<EntityNotification> fetchNetworkAdministrationInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, timestampAfter, timestampBefore);
    }

    private Set<EntityNotification> fetchPersonalInboxByTimestampBetween(LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        return findAllByInboxAndTimestampBetween(Inbox.PERSONAL, timestampAfter, timestampBefore);
    }

    public Set<EntityNotification> findAllByInboxAndTimestampBetween(Inbox inbox, LocalDateTime timestampAfter, LocalDateTime timestampBefore) {
        if (inbox == null || timestampAfter == null || timestampBefore == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndTimestampBetween(inbox, timestampAfter, timestampBefore);
    }
}
