package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.monitors.notifications.EntityNotification;

public interface Notifier <T> {
    EntityNotification initializeNotification(T entity);
    void addInboxKeys(EntityNotification notification, T entity, boolean reload);
    String getDiff(T entity);
}
