package dreamdev.moniepoint.exceptions;

/**
 * Thrown when a voter lookup yields no result.
 */
public class VoterNotFoundException extends ElectionAppException {

    public VoterNotFoundException(String identifier) {
        super("No voter found with identifier: '" + identifier + "'.");
    }
}
