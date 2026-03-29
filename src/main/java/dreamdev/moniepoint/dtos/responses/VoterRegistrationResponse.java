package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoterRegistrationResponse {
    private String voterId;
    private String fullName;
    private String email;
    private LocalDateTime registeredAt;
}
