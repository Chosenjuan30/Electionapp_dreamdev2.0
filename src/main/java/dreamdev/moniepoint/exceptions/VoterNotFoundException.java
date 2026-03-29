package dreamdev.moniepoint.exceptions;

public class VoterNotFoundException extends ElectionAppException {
    public VoterNotFoundException(String identifier) {
        super("No voter found with identifier: '" + identifier + "'.");
    }
}
