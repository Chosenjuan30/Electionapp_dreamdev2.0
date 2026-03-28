package dreamdev.moniepoint;

import dreamdev.moniepoint.data.repositories.VoterRepository;
import dreamdev.moniepoint.data.repositories.VoterRepositoryImpl;
import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;
import dreamdev.moniepoint.exceptions.*;
import dreamdev.moniepoint.services.VoterService;
import dreamdev.moniepoint.services.VoterServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("VoterService Tests")
public class VoterServiceTest {

    private VoterService voterService;

    @BeforeEach
    void setUp() {
        VoterRepository voterRepository = new VoterRepositoryImpl();
        voterService = new VoterServiceImpl(voterRepository);
    }

    // ─────────────────── Registration Tests ───────────────────

    @Test
    @DisplayName("Should register a voter successfully with valid details")
    void registerVoter_withValidDetails_shouldSucceed() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "Sadiq", "Ibrahim", "sadiq.ibrahim@dreamdev.com", "password123", "password123"
        );

        ApiResponse<VoterRegistrationResponse> response = voterService.registerVoter(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
        assertThat(response.getData().getFullName()).isEqualTo("John Doe");
        assertThat(response.getData().getEmail()).isEqualTo("john.doe@dreamdev.com");
        assertThat(response.getData().getVoterId()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw when email is already registered")
    void registerVoter_withDuplicateEmail_shouldThrowVoterAlreadyExistsException() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "John", "Doe", "john@moniepoint.com", "pass123", "pass123"
        );
        voterService.registerVoter(request);

        VoterRegistrationRequest duplicate = buildRegistrationRequest(
                "Jane", "Smith", "john@moniepoint.com", "pass456", "pass456"
        );

        assertThatThrownBy(() -> voterService.registerVoter(duplicate))
                .isInstanceOf(VoterAlreadyExistsException.class)
                .hasMessageContaining("john@moniepoint.com");
    }

    @Test
    @DisplayName("Should throw when passwords do not match")
    void registerVoter_withMismatchedPasswords_shouldThrowPasswordMismatchException() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "Ada", "Lovelace", "ada@dreamdev.com", "password1", "password2"
        );

        assertThatThrownBy(() -> voterService.registerVoter(request))
                .isInstanceOf(PasswordMismatchException.class);
    }

    @Test
    @DisplayName("Should throw when email format is invalid")
    void registerVoter_withInvalidEmail_shouldThrowElectionAppException() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "Test", "User", "not-an-email", "pass123", "pass123"
        );

        assertThatThrownBy(() -> voterService.registerVoter(request))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("valid email");
    }

    @Test
    @DisplayName("Should throw when password is shorter than 6 characters")
    void registerVoter_withShortPassword_shouldThrowElectionAppException() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "Test", "User", "test@dreamdev.com", "abc", "abc"
        );

        assertThatThrownBy(() -> voterService.registerVoter(request))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("6 characters");
    }

    @Test
    @DisplayName("Should throw when first name is blank")
    void registerVoter_withBlankFirstName_shouldThrowElectionAppException() {
        VoterRegistrationRequest request = buildRegistrationRequest(
                "", "Doe", "test@dreamdev.com", "pass123", "pass123"
        );

        assertThatThrownBy(() -> voterService.registerVoter(request))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("First name");
    }

    @Test
    @DisplayName("Should login a voter successfully with correct credentials")
    void loginVoter_withCorrectCredentials_shouldSucceed() {
        voterService.registerVoter(buildRegistrationRequest(
                "Emeka", "Obi", "emeka@dreamdev.com", "mypassword", "mypassword"
        ));

        ApiResponse<LoginResponse> response = voterService.loginVoter(
                LoginRequest.builder().identifier("emeka@dreamdev.com").password("mypassword").build()
        );

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getFullName()).isEqualTo("Emeka Obi");
        assertThat(response.getData().getRole()).isEqualTo("VOTER");
    }

    @Test
    @DisplayName("Should throw when login password is wrong")
    void loginVoter_withWrongPassword_shouldThrowInvalidLoginDetailsException() {
        voterService.registerVoter(buildRegistrationRequest(
                "Chidi", "Eze", "chidi@dreamdev.com", "correctpass", "correctpass"
        ));

        assertThatThrownBy(() -> voterService.loginVoter(
                LoginRequest.builder().identifier("chidi@dreamdev.com").password("wrongpass").build()
        )).isInstanceOf(InvalidLoginDetailsException.class);
    }

    @Test
    @DisplayName("Should throw when login email does not exist")
    void loginVoter_withUnknownEmail_shouldThrowInvalidLoginDetailsException() {
        assertThatThrownBy(() -> voterService.loginVoter(
                LoginRequest.builder().identifier("ghost@dreamdev.com").password("anypass").build()
        )).isInstanceOf(InvalidLoginDetailsException.class);
    }


    private VoterRegistrationRequest buildRegistrationRequest(String firstName, String lastName,
                                                               String email, String password,
                                                               String confirmPassword) {
        return VoterRegistrationRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(password)
                .confirmPassword(confirmPassword)
                .build();
    }
}
