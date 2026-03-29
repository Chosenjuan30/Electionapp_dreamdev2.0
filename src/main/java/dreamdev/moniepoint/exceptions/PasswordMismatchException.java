package dreamdev.moniepoint.exceptions;

public class PasswordMismatchException extends ElectionAppException {
    public PasswordMismatchException() {
        super("Password and confirm password do not match. Please try again.");
    }
}
