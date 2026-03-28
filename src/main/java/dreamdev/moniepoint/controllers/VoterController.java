package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;
import dreamdev.moniepoint.services.VoterService;

import java.util.List;

/**
 * Controller layer for all voter-related operations.
 *
 * <p>Acts as the bridge between the console UI ({@code Main}) and the
 * {@link VoterService}. It delegates entirely to the service and never
 * contains business logic — keeping the separation of concerns clean.</p>
 */
public class VoterController {

    private final VoterService voterService;

    public VoterController(VoterService voterService) {
        this.voterService = voterService;
    }

    /**
     * Handles voter registration requests from the console.
     *
     * @param request the voter's registration details
     * @return the service response encapsulated in an {@link ApiResponse}
     */
    public ApiResponse<VoterRegistrationResponse> registerVoter(VoterRegistrationRequest request) {
        return voterService.registerVoter(request);
    }

    /**
     * Handles voter login requests from the console.
     *
     * @param request the voter's login credentials
     * @return the service response encapsulated in an {@link ApiResponse}
     */
    public ApiResponse<LoginResponse> loginVoter(LoginRequest request) {
        return voterService.loginVoter(request);
    }

    /**
     * Retrieves all registered voters for admin review.
     *
     * @return a list of all voters wrapped in an {@link ApiResponse}
     */
    public ApiResponse<List<VoterRegistrationResponse>> getAllVoters() {
        return voterService.getAllVoters();
    }
}
