package dreamdev.moniepoint.exceptions;

public class VoterAlreadyVotedException extends ElectionAppException {
    public VoterAlreadyVotedException(String voterName, String electionTitle) {
        super("'" + voterName + "' has already voted in '" + electionTitle + "'. Each voter may only vote once.");
    }
}
