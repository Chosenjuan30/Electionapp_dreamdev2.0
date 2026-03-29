package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultResponse {
    private String electionId;
    private String electionTitle;
    private List<CandidateResult> results;
    private String winner;
    private int totalVotes;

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
        private double percentage;
    }
}
