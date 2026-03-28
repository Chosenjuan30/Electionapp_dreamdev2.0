package dreamdev.moniepoint.exceptions;

/**
 * Thrown when a voter attempts to cast a second vote in an election
 * in which they have already participated.
 */
public class VoterAlreadyVotedException extends ElectionAppException {

    public VoterAlreadyVotedException(String voterName, String electionTitle) {
        super("'" + voterName + "' has already voted in the election: '" + electionTitle + "'. Each voter may only vote once.");
    }
}
