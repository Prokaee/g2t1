package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.monitors.notifications.EntityNotification;

/**
 * Interface defining notification-related operations for entities of type {@code T}.
 * <p>
 * Implementations are responsible for creating notifications, managing inbox keys,
 * and generating difference descriptions for entity changes.
 * </p>
 *
 * @param <T> the type of entity this notifier handles
 */
public interface Notifier <T> {
    /**
     * Initializes a new {@link EntityNotification} for the given entity.
     *
     * @param entity the entity for which to create the notification
     * @return an initialized notification instance
     */
    EntityNotification initializeNotification(T entity);

    /**
     * Adds inbox keys to the given notification based on the provided entity.
     * <p>
     * The {@code reload} flag indicates whether the entity should be reloaded
     * (typically from the database) before adding the inbox keys.
     * </p>
     *
     * @param notification the notification to which inbox keys should be added
     * @param entity       the entity providing the keys
     * @param reload       whether to reload the entity before adding keys
     */
    void addInboxKeys(EntityNotification notification, T entity, boolean reload);


    /**
     * Computes a textual representation of the difference between the
     * current and previous state of the given entity.
     *
     * @param entity the entity to compare
     * @return a string describing the differences found
     */
    String getDiff(T entity);
}
