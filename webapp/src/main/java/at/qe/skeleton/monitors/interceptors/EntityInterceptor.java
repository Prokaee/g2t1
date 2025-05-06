package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.exceptions.NotificationNotGeneratedException;
import at.qe.skeleton.monitors.logger.Loggable;
import at.qe.skeleton.monitors.logger.Logger;
import at.qe.skeleton.monitors.notifications.EntityNotification;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import org.apache.logging.log4j.util.TriConsumer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.data.domain.Persistable;

import java.util.function.Function;

public class EntityInterceptor <T extends Persistable<Long> & Loggable> implements Interceptor{

    private final EntityNotificationService entityNotificationService;
    private final String label;
    private final Function<T, EntityNotification> notificationInitializer;
    private final TriConsumer<EntityNotification, T, Boolean> inboxKeyAdder;
    private final Function<T, String> diff;
    private final Logger<T> logger;

    public EntityInterceptor(EntityNotificationService entityNotificationService,
                             String label, Function<T, EntityNotification> notificationInitializer,
                             TriConsumer<EntityNotification, T, Boolean> inboxKeyAdder, Function<T, String> diff,
                             Logger<T> logger) {
        this.entityNotificationService = entityNotificationService;
        this.label = label;
        this.notificationInitializer = notificationInitializer;
        this.inboxKeyAdder = inboxKeyAdder;
        this.diff = diff;
        this.logger = logger;
    }

    @Override
    public Object interceptAroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        T entity = (T) joinPoint.getArgs()[0];
        if (entity == null) {
            throw new IllegalArgumentException(label + " cannot be null.");
        }

        boolean isCreate;
        EntityNotification entityNotification = notificationInitializer.apply(entity);

        if (entity.isNew()) {
            isCreate = true;
            entityNotification.setBody("New " + label + " created.");
        } else {
            isCreate = false;
            try {
                entityNotification.setBody(diff.apply(entity));
            } catch (Exception e) {
                entityNotification.setBody(label + " updated.");
            }
        }
        try {
            inboxKeyAdder.accept(entityNotification, entity, true);
        } catch (Exception ignored) {}

        T result = (T) joinPoint.proceed();

        try {
            inboxKeyAdder.accept(entityNotification, result, false);
        } catch (Exception ignored) {}

        Long id = result.getId();
        entityNotification.setEntityId(id);
        entityNotification.setSubject(entityNotification.getSubject().formatted(id));

        if (!entityNotification.getBody().isEmpty()) {
            try {
                entityNotificationService.save(entityNotification);
            } catch (Exception e) {
                throw new NotificationNotGeneratedException("Could not generate Message: " + entityNotification);
            }
        }

        if (isCreate) {
            logger.logCreate(joinPoint, entity);
        } else {
            logger.logUpdate(joinPoint, entity);
        }

        return result;
    }

    @Override
    public Object interceptAroundDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        T entity = (T) joinPoint.getArgs()[0];
        if (entity == null) {
            throw new IllegalArgumentException(label + " cannot be null.");
        }
        EntityNotification entityNotification = notificationInitializer.apply(entity);

        Long id = entity.getId();

        inboxKeyAdder.accept(entityNotification, entity, false);

        Object result = joinPoint.proceed();

        entityNotification.setEntityId(id);
        entityNotification.setSubject(entityNotification.getSubject().formatted(id));
        entityNotification.setBody(label + " deleted.");

        entityNotificationService.save(entityNotification);
        logger.logDelete(joinPoint, entity);

        return result;
    }
}
