package dreamdev.moniepoint.services;

import dreamdev.moniepoint.data.models.Admin;
import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.exceptions.ElectionAppException;
import dreamdev.moniepoint.exceptions.InvalidLoginDetailsException;
import dreamdev.moniepoint.utils.Validator;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Concrete implementation of {@link AdminService}.
 *
 * <p>The admin account is injected at construction time from {@code Main},
 * keeping bootstrapping concerns out of the service layer.</p>
 */
public class AdminServiceImpl implements AdminService {

    private final Admin admin;

    public AdminServiceImpl(Admin admin) {
        this.admin = admin;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses BCrypt's constant-time comparison to prevent timing attacks.</p>
     */
    @Override
    public ApiResponse<LoginResponse> loginAdmin(LoginRequest request) {
        if (!Validator.isNotBlank(request.getIdentifier()) || !Validator.isNotBlank(request.getPassword())) {
            throw new ElectionAppException("Username and password are required.");
        }

        boolean usernameMatches = admin.getUsername().equalsIgnoreCase(request.getIdentifier().trim());
        boolean passwordMatches = BCrypt.checkpw(request.getPassword(), admin.getPassword());

        if (!usernameMatches || !passwordMatches) {
            throw new InvalidLoginDetailsException();
        }

        LoginResponse response = LoginResponse.builder()
                .userId(admin.getId())
                .fullName("Administrator")
                .email(admin.getUsername())
                .role("ADMIN")
                .build();

        return ApiResponse.success("Admin login successful. Welcome back!", response);
    }
}
