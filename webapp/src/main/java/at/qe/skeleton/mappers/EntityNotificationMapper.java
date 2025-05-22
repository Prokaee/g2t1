package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.EntityNotificationDTO;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import org.springframework.stereotype.Service;

/**
 * Mapping between EntityNotificationDTO and EntityNotification.
 */
@Service
public class EntityNotificationMapper implements DTOMapper<EntityNotification, EntityNotificationDTO> {

    @Override
    public EntityNotificationDTO mapTo(EntityNotification entity) {
        return new EntityNotificationDTO(
                entity.getId(),
                entity.getEntityId(),
                entity.getEntityName(),
                entity.getSubject(),
                entity.getBody(),
                entity.getTimestamp(),
                entity.getInbox(),
                entity.getInboxKeys()
        );
    }

    @Override
    public EntityNotification mapFrom(EntityNotificationDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
