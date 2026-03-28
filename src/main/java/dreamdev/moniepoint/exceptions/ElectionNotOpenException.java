package dreamdev.moniepoint.exceptions;

import dreamdev.moniepoint.data.models.ElectionStatus;

/**
 * Thrown when a voting or administrative action is attempted on an election
 * that is not in the expected lifecycle state.
 */
public class ElectionNotOpenException extends ElectionAppException {

    public ElectionNotOpenException(String electionTitle, ElectionStatus currentStatus) {
        super("Election '" + electionTitle + "' is not currently open for voting. Current status: " + currentStatus + ".");
    }
}
