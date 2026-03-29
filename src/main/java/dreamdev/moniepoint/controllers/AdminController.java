package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.exceptions.ElectionAppException;
import dreamdev.moniepoint.exceptions.InvalidLoginDetailsException;
import dreamdev.moniepoint.utils.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for admin authentication.
 *
 * <p>Admin credentials are loaded from {@code application.properties}.
 * There is no self-registration for admins — credentials are pre-configured.</p>
 *
 * <pre>
 *   POST  /api/admin/login  → Authenticate as admin
 * </pre>
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    /**
     * POST /api/admin/login
     *
     * Request body:
     * {
     *   "email": "admin",
     *   "password": "admin123"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginAdmin(
            @RequestBody LoginRequest request) {

        if (Validator.isNotBlank(request.getEmail()) || Validator.isNotBlank(request.getPassword())) {
            throw new ElectionAppException("Username and password are required.");
        }

        if (!adminUsername.equalsIgnoreCase(request.getEmail().trim())) {
            throw new InvalidLoginDetailsException();
        }

        if (!request.getPassword().equals(adminPassword)) {
            throw new InvalidLoginDetailsException();
        }

        LoginResponse loginResponse = LoginResponse.builder()
                .userId("admin-001")
                .fullName("Administrator")
                .email(adminUsername)
                .role("ADMIN")
                .build();

        return ResponseEntity.ok(ApiResponse.success("Admin login successful. Welcome back!", loginResponse));
    }
}
