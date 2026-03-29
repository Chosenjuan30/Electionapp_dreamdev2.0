package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;
import dreamdev.moniepoint.services.VoterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for all voter-related endpoints.
 *
 * <p>Delegates entirely to {@link VoterService} — contains zero business logic.
 * All exceptions are handled centrally by {@code GlobalExceptionHandler}.</p>
 *
 * <pre>
 *   POST  /api/voters/register  → Register a new voter
 *   POST  /api/voters/login     → Login as a voter
 *   GET   /api/voters           → Get all registered voters
 * </pre>
 */
@RestController
@RequestMapping("/api/voters")
public class VoterController {

    private final VoterService voterService;

    @Autowired
    public VoterController(VoterService voterService) {
        this.voterService = voterService;
    }

    /**
     * POST /api/voters/register
     *
     * Request body:
     * {
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "email": "john@dreamdev.com",
     *   "password": "secret123",
     *   "confirmPassword": "secret123"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<VoterRegistrationResponse>> registerVoter(
            @RequestBody VoterRegistrationRequest request) {

        ApiResponse<VoterRegistrationResponse> response = voterService.registerVoter(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/voters/login
     *
     * Request body:
     * {
     *   "email": "john@dreamdev.com",
     *   "password": "secret123"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginVoter(
            @RequestBody LoginRequest request) {

        ApiResponse<LoginResponse> response = voterService.loginVoter(request);
        return ResponseEntity.ok(response);
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<VoterRegistrationResponse>>> getAllVoters() {
        ApiResponse<List<VoterRegistrationResponse>> response = voterService.getAllVoters();
        return ResponseEntity.ok(response);
    }
}
