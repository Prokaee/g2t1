package at.qe.skeleton.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a connection to a RaspberryPi could not be established.
 * Uses {@link ResponseStatus} to return status {@code 500 (Internal Server Error)}
 * when thrown in a Spring REST Controller.
 */
@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class CouldNotConnectToRaspberryPiException extends Error {
    public CouldNotConnectToRaspberryPiException(String message) {
        super(message);
    }
}
