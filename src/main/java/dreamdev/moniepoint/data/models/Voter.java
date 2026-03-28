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
public class Voter {


    private String id;

    private String firstName;

    private String lastName;


    private String email;


    private String password;


    @Builder.Default
    private boolean hasVoted = false;


    @Builder.Default
    private LocalDateTime registeredAt = LocalDateTime.now();


    public String getFullName() {
        return firstName + " " + lastName;
    }
}
