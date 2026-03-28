package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response payload returned after a voter successfully registers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoterRegistrationResponse {

    /** The system-generated unique ID for the newly registered voter. */
    private String voterId;

    /** Full name of the registered voter. */
    private String fullName;

    /** Email address of the registered voter. */
    private String email;

    /** Timestamp of successful registration. */
    private LocalDateTime registeredAt;

    public static Object builder() {
        return null;
    }
}
