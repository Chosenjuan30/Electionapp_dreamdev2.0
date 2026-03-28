package dreamdev.moniepoint.exceptions;

/**
 * Base unchecked exception for all application-specific errors.
 * All custom exceptions in this system extend this class,
 * enabling callers to catch all domain errors with a single catch block if needed.
 */
public class ElectionAppException extends RuntimeException {

    public ElectionAppException(String message) {
        super(message);
    }

    public ElectionAppException(String message, Throwable cause) {
        super(message, cause);
    }
}
