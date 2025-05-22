package at.qe.skeleton.exceptions;

/**
 * Exception thrown when a notification could not be generated.
 * This class is part of the skeleton project provided for students of the
 * course "Software Engineering" offered by Innsbruck University.
 */
public class NotificationNotGeneratedException extends ErrorException {
    public NotificationNotGeneratedException(String message) {
        super(message);
    }
}
