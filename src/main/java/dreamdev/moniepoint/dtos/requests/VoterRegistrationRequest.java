package dreamdev.moniepoint.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object carrying the information needed to register a new voter.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoterRegistrationRequest {

    private String firstName;

    private String lastName;

    /** Must be unique across all registered voters. */
    private String email;

    /** Plain-text password; will be hashed before storage. */
    private String password;

    /** Confirmation field to prevent typo-related lockouts. */
    private String confirmPassword;
}
