package at.qe.skeleton.controllers;

import at.qe.skeleton.exceptions.CouldNotDeleteEntityException;
import at.qe.skeleton.exceptions.Mp3FileException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

/**
 * Global exception handler for the application.
 * Catches common exceptions and returns meaningful HTTP responses.
 */
@ControllerAdvice
public class ExceptionHandlerController {

    /**
     * Handles EntityNotFoundException and returns HTTP 404.
     *
     * @param ex the exception thrown when an entity is not found
     * @return ResponseEntity with status 404 and error message
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Error: " + ex.getMessage());
    }

    /**
     * Handles ResponseStatusException and returns the corresponding HTTP status.
     *
     * @param ex the ResponseStatusException thrown with a specific status
     * @return ResponseEntity with the status code and error message from the exception
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatusException(ResponseStatusException ex) {
        return ResponseEntity
                .status(ex.getStatusCode())
                .body("Error: " + ex.getMessage());
    }

    /**
     * Handles IllegalArgumentException and returns HTTP 400.
     *
     * @param ex the exception thrown for invalid arguments
     * @return ResponseEntity with status 400 and error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Error: " + ex.getMessage());
    }

    /**
     * Handles Mp3FileException and returns HTTP 500.
     *
     * @param ex the exception thrown if errors during mp3-file-operations occur
     * @return ResponseEntity with status 500 and appropriate error message
     */
    @ExceptionHandler(Mp3FileException.class)
    public ResponseEntity<String> handleMp3FileException(Mp3FileException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error during Mp3FileOperation! Cause: " + ex.getMessage());
    }

    /**
     * Handles SecurityExceptions and returns HTTP 403.
     *
     * @param ex the exception thrown if unauthorized operations happen
     * @return ResponseEntity with status 403 and error message
     */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<String> handleSecurityException(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    /**
     * Handles CouldNotDeleteEntityExceptions and returns HTTP 409.
     *
     * @param ex the exception thrown if an entity couldn't be deleted
     *      * @return ResponseEntity with status 409 and error message
     */
    @ExceptionHandler(CouldNotDeleteEntityException.class)
    public ResponseEntity<String> handleCouldNotDeleteEntityException(CouldNotDeleteEntityException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }


    /**
     * Handles all other exceptions and returns HTTP 500.
     *
     * @param ex the exception thrown
     * @return ResponseEntity with status 500 and error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + ex.getMessage());
    }

}
