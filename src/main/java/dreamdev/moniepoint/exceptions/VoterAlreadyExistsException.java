package dreamdev.moniepoint.exceptions;

/**
 * Thrown when a registration attempt is made with an email that already belongs
 * to a registered voter.
 */
public class VoterAlreadyExistsException extends ElectionAppException {

    public VoterAlreadyExistsException(String email) {
        super("A voter with the email '" + email + "' is already registered.");
    }
}
