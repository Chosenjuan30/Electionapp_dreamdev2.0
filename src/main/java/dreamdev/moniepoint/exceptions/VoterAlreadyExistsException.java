package dreamdev.moniepoint.exceptions;

public class VoterAlreadyExistsException extends ElectionAppException {
    public VoterAlreadyExistsException(String email) {
        super("A voter with the email '" + email + "' is already registered.");
    }
}
