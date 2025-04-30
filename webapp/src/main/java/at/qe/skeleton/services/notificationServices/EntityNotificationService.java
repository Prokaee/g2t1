package at.qe.skeleton.services.notificationServices;

import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.repositories.notificationRepositories.EntityNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EntityNotificationService {
    private final EntityNotificationRepository entityNotificationRepository;

    @Autowired
    public EntityNotificationService(EntityNotificationRepository entityNotificationRepository) {
        this.entityNotificationRepository = entityNotificationRepository;
    }

    public EntityNotification save(EntityNotification entityNotification) {
        if (entityNotification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        entityNotification.setId(null);
        entityNotificationRepository.save(entityNotification);
        return entityNotification;
    }
}
