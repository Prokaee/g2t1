package at.qe.skeleton.exceptions;

public class BadReturnFromRaspberryPiException extends ErrorException {
    public BadReturnFromRaspberryPiException(String message) {
        super(message);
    }
}
