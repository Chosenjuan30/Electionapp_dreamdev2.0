package dreamdev.moniepoint.services;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;

import java.util.List;

public interface VoterService {

    ApiResponse<VoterRegistrationResponse> registerVoter(VoterRegistrationRequest request);

    ApiResponse<LoginResponse> loginVoter(LoginRequest request);

    ApiResponse<List<VoterRegistrationResponse>> getAllVoters();
}
