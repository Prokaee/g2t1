package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Userx;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a log event containing detailed information about
 * a particular action or exception within the system.
 * <p>
 * Includes metadata such as the user involved, severity level,
 * event type, timestamp, and an associated message or loggable entity.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
public class LogEvent {
    private Userx user;
    private LogSeverity severity;
    private LogEventType eventType;
    private LocalDate date;
    private LocalTime time;
    private String message;
    private Loggable loggable;

    /**
     * Constructs a new LogEvent with an exception cause as the loggable.
     *
     * @param user      the user associated with the event
     * @param severity  the severity level of the event
     * @param eventType the type of the event
     * @param date      the date of the event
     * @param time      the time of the event
     * @param message   the descriptive message
     * @param e         the Throwable causing this event, logged as the loggable
     */
    public LogEvent(Userx user, LogSeverity severity, LogEventType eventType, LocalDate date, LocalTime time, String message, Throwable e) {
        this.loggable = new Loggable() {
            @Override
            public String toString() {
                return String.format("%s cause: %s", e.getClass().getSimpleName().split("\\$")[0], e.getMessage());
            }
        };
        this.user = user;
        this.severity = severity;
        this.eventType = eventType;
        this.date = date;
        this.time = time;
        this.message = message;
    }

    /**
     * Returns the formatted date as a string in the pattern "dd.MM.yyyy".
     *
     * @return formatted date string
     */
    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    /**
     * Returns the formatted time as a string in the pattern "HH:mm:ss".
     *
     * @return formatted time string
     */
    public String getFormattedTime() {
        return time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /**
     * Returns a string representation of the log event, including severity,
     * user, event type, loggable details, formatted date and time, and the message.
     *
     * @return formatted string describing the log event
     */
    @Override
    public String toString() {
        String userStr = user == null ? "No User available" : user.toString();
        return String.format("%s - %s: %s %s [%s %s]\t\t%s", severity, userStr, eventType, loggable.toString(), getFormattedDate(), getFormattedTime(), getMessage());
    }
}