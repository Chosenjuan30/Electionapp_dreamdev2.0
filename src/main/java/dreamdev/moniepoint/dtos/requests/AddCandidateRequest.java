package dreamdev.moniepoint.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AddCandidateRequest {
    private String firstName;
    private String lastName;
    private String party;
    private String position;
    private String manifesto;
}
