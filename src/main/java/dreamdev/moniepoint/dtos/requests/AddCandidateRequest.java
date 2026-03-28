package dreamdev.moniepoint.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for adding a candidate to an existing election.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddCandidateRequest {

    /** The election this candidate is being added to. */
    private String electionId;

    private String firstName;

    private String lastName;


    private String party;


    private String position;


    private String manifesto;
}
