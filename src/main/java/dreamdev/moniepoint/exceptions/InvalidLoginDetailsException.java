package dreamdev.moniepoint.exceptions;

public class InvalidLoginDetailsException extends ElectionAppException {
    public InvalidLoginDetailsException() {
        super("Invalid email or password. Please check your credentials and try again.");
    }
}
