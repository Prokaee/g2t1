package at.qe.skeleton.monitors.interceptors;

import at.qe.skeleton.monitors.notifications.EntityNotification;

public interface Notifier <T> {
    EntityNotification initializeNotification(T entity);
    String getDiff(T entity);
}
