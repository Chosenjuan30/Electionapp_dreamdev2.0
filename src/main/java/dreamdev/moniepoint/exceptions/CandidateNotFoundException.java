package dreamdev.moniepoint.exceptions;

/**
 * Thrown when a candidate lookup within an election yields no result.
 */
public class CandidateNotFoundException extends ElectionAppException {

    public CandidateNotFoundException(String candidateId) {
        super("No candidate found with ID: '" + candidateId + "'.");
    }
}
