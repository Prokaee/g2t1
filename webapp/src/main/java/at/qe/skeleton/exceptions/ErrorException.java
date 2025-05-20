package at.qe.skeleton.exceptions;

/**
 * Base exception class for all errors in the skeleton project.
 * Extends {@link RuntimeException}.
 */
public class ErrorException extends RuntimeException {
  public ErrorException(String message) {
    super(message);
  }
}
