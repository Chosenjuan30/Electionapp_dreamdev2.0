package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload returned after a successful login attempt.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /** The unique ID of the authenticated user. */
    private String userId;

    /** Full display name of the authenticated user. */
    private String fullName;

    /** Email address of the authenticated user. */
    private String email;

    /** Role of the authenticated user — either "VOTER" or "ADMIN". */
    private String role;
}
