package at.qe.skeleton.monitors.logger;

import at.qe.skeleton.model.Userx;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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

    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    public String getFormattedTime() {
        return time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Override
    public String toString() {
        String userStr = user == null ? "No User available" : user.toString();
        return String.format("%s - %s: %s %s [%s %s]\t\t%s", severity, userStr, eventType, loggable.toString(), getFormattedDate(), getFormattedTime(), getMessage());
    }
}