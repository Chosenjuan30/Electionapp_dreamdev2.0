package dreamdev.moniepoint.services;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;

/**
 * Defines administrative authentication operations.
 * Admin credentials are bootstrapped at startup — there is no self-registration.
 */
public interface AdminService {

    /**
     * Authenticates the admin with the provided credentials.
     *
     * @param request the admin's login credentials
     * @return an ApiResponse containing session details on success
     */
    ApiResponse<LoginResponse> loginAdmin(LoginRequest request);
}
