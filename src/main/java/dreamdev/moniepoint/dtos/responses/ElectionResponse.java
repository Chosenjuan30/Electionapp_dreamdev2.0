package dreamdev.moniepoint.dtos.responses;

import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.ElectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response payload representing an election and its current state.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResponse {

    private String electionId;

    private String title;

    private String description;

    private ElectionStatus status;

    /** All candidates registered under this election. */
    private List<Candidate> candidates;

    /** Total number of votes cast so far in this election. */
    private int totalVotes;

    private LocalDateTime createdAt;
}
