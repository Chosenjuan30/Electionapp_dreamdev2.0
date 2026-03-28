package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response payload presenting the full results of a closed or ongoing election.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultResponse {

    private String electionId;

    private String electionTitle;

    /** Ordered list of candidate results, from highest to lowest vote count. */
    private List<CandidateResult> results;

    /** Name of the candidate who received the most votes. */
    private String winner;

    /** Total ballots cast in this election. */
    private int totalVotes;

    /**
     * Encapsulates a single candidate's result summary.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidateResult {

        private String candidateId;

        private String candidateName;

        private String party;

        private String position;

        private int voteCount;

        /** Percentage of total votes this candidate received, rounded to 2 decimal places. */
        private double percentage;
    }
}
