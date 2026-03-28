package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response payload returned after a vote is successfully cast.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteResponse {

    /** Unique ID of the recorded vote — useful for audit references. */
    private String voteId;

    /** Name of the voter who cast the ballot. */
    private String voterName;

    /** Name of the candidate who received the vote. */
    private String candidateName;

    /** Title of the election in which the vote was cast. */
    private String electionTitle;

    /** Exact timestamp when the vote was recorded. */
    private LocalDateTime votedAt;
}
