package dreamdev.moniepoint.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vote {

    private String id;
    private String voterId;
    private String candidateId;
    private String electionId;

    @Builder.Default
    private LocalDateTime votedAt = LocalDateTime.now();
}
