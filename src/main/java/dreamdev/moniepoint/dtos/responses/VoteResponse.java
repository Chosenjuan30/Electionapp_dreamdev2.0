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


    private String voteId;


    private String voterName;


    private String candidateName;


    private String electionTitle;

    private LocalDateTime votedAt;
}
