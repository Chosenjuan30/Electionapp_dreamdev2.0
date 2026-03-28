package dreamdev.moniepoint.exceptions;

/**
 * Thrown when an election lookup yields no result.
 */
public class ElectionNotFoundException extends ElectionAppException {

    public ElectionNotFoundException(String electionId) {
        super("No election found with ID: '" + electionId + "'.");
    }
}
