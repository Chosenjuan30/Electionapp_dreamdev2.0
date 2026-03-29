package dreamdev.moniepoint.dtos.responses;

import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.ElectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResponse {
    private String electionId;
    private String title;
    private String description;
    private ElectionStatus status;
    private List<Candidate> candidates;
    private int totalVotes;
    private LocalDateTime createdAt;
}
