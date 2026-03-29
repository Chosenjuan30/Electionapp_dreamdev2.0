package dreamdev.moniepoint.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {

    private String id;
    private String firstName;
    private String lastName;
    private String party;
    private String position;
    private String manifesto;

    @Builder.Default
    private int voteCount = 0;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void incrementVoteCount() {
        this.voteCount++;
    }
}
