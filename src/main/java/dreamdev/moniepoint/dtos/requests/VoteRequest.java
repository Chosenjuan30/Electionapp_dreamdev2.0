package dreamdev.moniepoint.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VoteRequest {
    private String voterId;
    private String candidateId;
    private String electionId;
}
