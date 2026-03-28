package dreamdev.moniepoint.services;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;

import java.util.List;

/**
 * Defines all voter-related business operations.
 */
public interface VoterService {

    /**
     * Registers a new voter in the system.
     *
     * @param request the voter's registration details
     * @return an ApiResponse containing the registration result
     */
    ApiResponse<VoterRegistrationResponse> registerVoter(VoterRegistrationRequest request);

    /**
     * Authenticates a voter using email and password.
     *
     * @param request the login credentials
     * @return an ApiResponse containing session details on success
     */
    ApiResponse<LoginResponse> loginVoter(LoginRequest request);

    /**
     * Returns a summary of all registered voters.
     *
     * @return an ApiResponse containing the list of all voters
     */
    ApiResponse<List<VoterRegistrationResponse>> getAllVoters();
}
