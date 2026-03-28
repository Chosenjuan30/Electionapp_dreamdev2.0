package dreamdev.moniepoint.dtos.requests;

import jdk.jfr.DataAmount;
import lombok.*;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Data Transfer Object for login attempts (voters and admin).
 */
@DataAmount
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {


    @Getter
    private String identifier;


    private String password;

    public String getPassword() {
        return  BCrypt.hashpw(password, BCrypt.gensalt());
    }
}
