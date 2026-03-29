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
class VoterServiceTest {

    private VoterService voterService;

    @BeforeEach
    void setUp() {
        VoterRepository voterRepository = new VoterRepositoryImpl();
        voterService = new VoterServiceImpl(voterRepository);
    }

    @Test
    @DisplayName("Should register a voter successfully with valid details")
    void registerVoter_withValidDetails_shouldSucceed() {
        VoterRegistrationRequest request = buildRequest(
                "John", "Doe", "john@dreamdev.com", "pass123", "pass123");

        ApiResponse<VoterRegistrationResponse> response = voterService.registerVoter(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getFullName()).isEqualTo("John Doe");
        assertThat(response.getData().getEmail()).isEqualTo("john@dreamdev.com");
        assertThat(response.getData().getVoterId()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw when email is already registered")
    void registerVoter_duplicateEmail_shouldThrow() {
        voterService.registerVoter(buildRequest("John", "Doe", "john@dreamdev.com", "pass123", "pass123"));

        assertThatThrownBy(() ->
                voterService.registerVoter(buildRequest("Jane", "Doe", "john@dreamdev.com", "pass456", "pass456"))
        ).isInstanceOf(VoterAlreadyExistsException.class);
    }

    @Test
    @DisplayName("Should throw when passwords do not match")
    void registerVoter_passwordMismatch_shouldThrow() {
        assertThatThrownBy(() ->
                voterService.registerVoter(buildRequest("Ada", "Obi", "ada@dreamdev.com", "pass1", "pass2"))
        ).isInstanceOf(PasswordMismatchException.class);
    }

    @Test
    @DisplayName("Should throw when email format is invalid")
    void registerVoter_invalidEmail_shouldThrow() {
        assertThatThrownBy(() ->
                voterService.registerVoter(buildRequest("Test", "User", "not-an-email", "pass123", "pass123"))
        ).isInstanceOf(ElectionAppException.class)
         .hasMessageContaining("valid email");
    }

    @Test
    @DisplayName("Should throw when password is too short")
    void registerVoter_shortPassword_shouldThrow() {
        assertThatThrownBy(() ->
                voterService.registerVoter(buildRequest("Test", "User", "test@dreamdev.com", "abc", "abc"))
        ).isInstanceOf(ElectionAppException.class)
         .hasMessageContaining("6 characters");
    }

    @Test
    @DisplayName("Should login a voter successfully with correct credentials")
    void loginVoter_correctCredentials_shouldSucceed() {
        voterService.registerVoter(buildRequest("Emeka", "Obi", "emeka@dreamdev.com", "mypass1", "mypass1"));

        ApiResponse<LoginResponse> response = voterService.loginVoter(
                LoginRequest.builder().email("emeka@dreamdev.com").password("mypass1").build());

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getFullName()).isEqualTo("Emeka Obi");
        assertThat(response.getData().getRole()).isEqualTo("VOTER");
    }

    @Test
    @DisplayName("Should throw when login password is wrong")
    void loginVoter_wrongPassword_shouldThrow() {
        voterService.registerVoter(buildRequest("Chidi", "Eze", "chidi@dreamdev.com", "correct", "correct"));

        assertThatThrownBy(() ->
                voterService.loginVoter(LoginRequest.builder().email("chidi@dreamdev.com").password("wrong").build())
        ).isInstanceOf(InvalidLoginDetailsException.class);
    }

    @Test
    @DisplayName("Should throw when login email does not exist")
    void loginVoter_unknownEmail_shouldThrow() {
        assertThatThrownBy(() ->
                voterService.loginVoter(LoginRequest.builder().email("ghost@dreamdev.com").password("any").build())
        ).isInstanceOf(InvalidLoginDetailsException.class);
    }

    private VoterRegistrationRequest buildRequest(String first, String last,
                                                   String email, String pass, String confirm) {
        return VoterRegistrationRequest.builder()
                .firstName(first).lastName(last)
                .email(email).password(pass).confirmPassword(confirm)
                .build();
    }
}
