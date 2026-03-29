package dreamdev.moniepoint.exceptions;

public class CandidateNotFoundException extends ElectionAppException {
    public CandidateNotFoundException(String candidateId) {
        super("No candidate found with ID: '" + candidateId + "'.");
    }
}
