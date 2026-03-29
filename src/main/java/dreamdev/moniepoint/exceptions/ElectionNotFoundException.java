package dreamdev.moniepoint.exceptions;

public class ElectionNotFoundException extends ElectionAppException {
    public ElectionNotFoundException(String electionId) {
        super("No election found with ID: '" + electionId + "'.");
    }
}
