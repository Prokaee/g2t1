package at.qe.skeleton.monitors.logger;


/**
 * Defines the types of log events that can occur within the system.
 * <p>
 * Used to categorize log entries based on the kind of operation or event:
 * </p>
 * <ul>
 *     <li>{@link #CREATED} — Indicates that a new entity or resource was created.</li>
 *     <li>{@link #UPDATED} — Indicates that an existing entity or resource was updated.</li>
 *     <li>{@link #DELETED} — Indicates that an entity or resource was deleted.</li>
 *     <li>{@link #EXCEPTION} — Represents an exception or error event.</li>
 *     <li>{@link #OTHER} — Represents any other types of events not covered by the above.</li>
 * </ul>
 */
public enum LogEventType {
    CREATED,
    UPDATED,
    DELETED,
    EXCEPTION,
    OTHER
}
