package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.services.AdminService;

/**
 * Controller layer for administrative authentication.
 *
 * <p>Delegates entirely to {@link AdminService}, maintaining a strict
 * separation between the console UI and business logic.</p>
 */
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Handles admin login requests from the console.
     *
     * @param request the admin's login credentials
     * @return the service response encapsulated in an {@link ApiResponse}
     */
    public ApiResponse<LoginResponse> loginAdmin(LoginRequest request) {
        return adminService.loginAdmin(request);
    }
}
