package at.qe.skeleton.monitors.logger;

/**
 * Enum representing the severity levels of log events.
 * <p>
 * Severity levels indicate the importance or urgency of the logged event.
 * </p>
 * <ul>
 *   <li>{@link #INFO} - Informational messages indicating normal operation.</li>
 *   <li>{@link #WARNING} - Warning messages indicating a potential problem or important situation.</li>
 *   <li>{@link #ERROR} - Error messages indicating a failure or serious issue.</li>
 * </ul>
 */
public enum LogSeverity {
    INFO,
    WARNING,
    ERROR,
}
