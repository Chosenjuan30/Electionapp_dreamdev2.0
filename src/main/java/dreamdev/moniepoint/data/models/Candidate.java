package dreamdev.moniepoint.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a candidate running in an election.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {

    /** Unique identifier for the candidate. */
    private String id;

    private String firstName;

    private String lastName;


    private String party;


    private String position;


    private String manifesto;

    /** Running tally of votes received. Incremented atomically during voting. */
    @Builder.Default
    private int voteCount = 0;

    /**
     * Returns the candidate's full display name.
     *
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Increments the vote count by one when a vote is cast for this candidate.
     */
    public void incrementVoteCount() {
        this.voteCount++;
    }
}
