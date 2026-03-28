package dreamdev.moniepoint.exceptions;

/**
 * Thrown when the password and confirmPassword fields do not match
 * during a registration attempt.
 */
public class PasswordMismatchException extends ElectionAppException {

    public PasswordMismatchException() {
        super("Password and confirm password do not match. Please try again.");
    }
}
