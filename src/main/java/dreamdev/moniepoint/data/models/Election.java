package dreamdev.moniepoint.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an Election event in the system.
 * An election has a lifecycle: PENDING → ONGOING → CLOSED.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Election {


    private String id;


    private String title;


    private String description;


    @Builder.Default
    private ElectionStatus status = ElectionStatus.PENDING;


    @Builder.Default
    private List<Candidate> candidates = new ArrayList<>();


    @Builder.Default
    private List<Vote> votes = new ArrayList<>();


    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();


    public boolean isOpen() {
        return this.status == ElectionStatus.ONGOING;
    }


    public boolean isClosed() {
        return this.status == ElectionStatus.CLOSED;
    }


    public int getTotalVotes() {
        return votes.size();
    }
}
