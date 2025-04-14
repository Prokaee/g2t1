package at.qe.skeleton.logger;

import at.qe.skeleton.model.Userx;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@AllArgsConstructor
public class LogEvent {
    Userx user;
    LogSeverity severity;
    LogEventType eventType;
    LocalDate date;
    LocalTime time;
    String message;
    Persistable<?> persistable;

    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    public String getFormattedTime() {
        return time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("%s - %s: %s %s [%s %s]\n\t\t%s", severity, user, eventType, persistable.toString(), getFormattedDate(), getFormattedTime(), getMessage());
    }
}