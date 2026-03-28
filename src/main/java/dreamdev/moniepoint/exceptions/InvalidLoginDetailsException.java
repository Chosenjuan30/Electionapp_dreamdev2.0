package dreamdev.moniepoint.exceptions;

/**
 * Thrown when login credentials do not match any stored account.
 * Intentionally vague to prevent user enumeration attacks.
 */
public class InvalidLoginDetailsException extends ElectionAppException {

    public InvalidLoginDetailsException() {
        super("Invalid email or password. Please check your credentials and try again.");
    }
}
