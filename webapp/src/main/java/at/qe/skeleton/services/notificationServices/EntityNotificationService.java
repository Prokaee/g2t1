package at.qe.skeleton.services.notificationServices;

import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.monitors.notifications.Inbox;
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

    @Autowired
    public EntityNotificationService(EntityNotificationRepository entityNotificationRepository, CommonService commonService) {
        this.entityNotificationRepository = entityNotificationRepository;
        this.commonService = commonService;
    }

    public EntityNotification save(EntityNotification entityNotification) {
        if (entityNotification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        entityNotification.setId(null);
        entityNotificationRepository.save(entityNotification);
        return entityNotification;
    }

    public Set<EntityNotification> fetchInboxes() {
        Userx user = commonService.getAuthenticatedUser();
        Set<Long> baseKeys = new HashSet<>(Set.of(-1L));
        Set<UserxRole> roles = user != null ? user.getRoles() : Set.of();

        Set<EntityNotification> notifications = new HashSet<>();

        Set<Long> networkKeys = new HashSet<>(baseKeys);
        if (user != null) {
            networkKeys.addAll(user.getNetworks().stream()
                    .map(Network::getId)
                    .collect(Collectors.toSet()));
        }

        Set<Long> personalKeys = new HashSet<>(baseKeys);
        if (user != null && user.getId() != null) {
            personalKeys.add(user.getId());
        }

        if (roles.contains(UserxRole.NET_ADMIN)) {
            notifications.addAll(fetchNetworkAdministrationInbox(networkKeys));
        }
        notifications.addAll(fetchNetworkInbox(networkKeys));
        notifications.addAll(fetchPersonalInbox(personalKeys));
        return notifications;
    }

    public Set<EntityNotification> fetchNewInboxes() {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return new HashSet<>();
        }
        Set<Long> baseKeys = new HashSet<>(Set.of(-1L));
        Set<UserxRole> roles = user.getRoles();
        LocalDateTime lastChecked = user.getLastCheckedNotifications();
        Set<EntityNotification> notifications = new HashSet<>();

        Set<Long> networkKeys = new HashSet<>(baseKeys);
        networkKeys.addAll(user.getNetworks().stream()
                .map(Network::getId)
                .collect(Collectors.toSet()));

        Set<Long> personalKeys = new HashSet<>(baseKeys);
        if (user.getId() != null) {
            personalKeys.add(user.getId());
        }

        if (roles.contains(UserxRole.NET_ADMIN)) {
            notifications.addAll(fetchNewNetworkAdministrationInbox(networkKeys, lastChecked));
        }
        notifications.addAll(fetchNewNetworkInbox(networkKeys, lastChecked));
        notifications.addAll(fetchNewPersonalInbox(personalKeys, lastChecked));
        return notifications;
    }

    public Set<EntityNotification> fetchPersonalInbox(Set<Long> personalKeys) {
        return findAllByInboxAndKey(Inbox.PERSONAL, personalKeys);
    }

    public Set<EntityNotification> fetchNewPersonalInbox(Set<Long> personalKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.PERSONAL, personalKeys, timestamp);
    }

    public Set<EntityNotification> fetchNetworkAdministrationInbox(Set<Long> networkKeys) {
        return findAllByInboxAndKey(Inbox.NETWORK_ADMINISTRATION, networkKeys);
    }

    public Set<EntityNotification> fetchNewNetworkAdministrationInbox(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK_ADMINISTRATION, networkKeys, timestamp);
    }

    public Set<EntityNotification> fetchNetworkInbox(Set<Long> networkKeys) {
        return findAllByInboxAndKey(Inbox.NETWORK, networkKeys);
    }

    public Set<EntityNotification> fetchNewNetworkInbox(Set<Long> networkKeys, LocalDateTime timestamp) {
        return findAllNewByInboxAndKey(Inbox.NETWORK, networkKeys, timestamp);
    }

    public Set<EntityNotification> findAllByInboxAndKey(Inbox inbox, Set<Long> keys) {
        if (inbox == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContains(inbox, keys);
    }

    public Set<EntityNotification> findAllNewByInboxAndKey(Inbox inbox, Set<Long> keys, LocalDateTime timestamp) {
        if (inbox == null) {
            return Set.of();
        }
        return entityNotificationRepository.findAllByInboxAndInboxKeysContainsAndTimestamp(inbox, keys, timestamp);
    }
}
