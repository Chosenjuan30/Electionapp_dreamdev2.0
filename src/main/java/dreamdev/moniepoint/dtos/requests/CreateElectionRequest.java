package dreamdev.moniepoint.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for creating a new election.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateElectionRequest {


    private String title;


    private String description;
}
