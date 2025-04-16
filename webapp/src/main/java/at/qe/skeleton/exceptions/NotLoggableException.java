package at.qe.skeleton.exceptions;

import at.qe.skeleton.logger.Loggable;

public class NotLoggableException extends WarningException implements Loggable {
    public NotLoggableException(String message) {
        super(message);
    }
}
