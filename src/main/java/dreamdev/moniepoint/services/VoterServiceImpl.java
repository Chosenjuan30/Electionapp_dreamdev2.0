package dreamdev.moniepoint.services;

import dreamdev.moniepoint.data.models.Voter;
import dreamdev.moniepoint.data.repositories.VoterRepository;
import dreamdev.moniepoint.dtos.requests.LoginRequest;
import dreamdev.moniepoint.dtos.requests.VoterRegistrationRequest;
import dreamdev.moniepoint.dtos.responses.ApiResponse;
import dreamdev.moniepoint.dtos.responses.LoginResponse;
import dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse;
import dreamdev.moniepoint.exceptions.*;
import dreamdev.moniepoint.utils.IdGenerator;
import dreamdev.moniepoint.utils.Mapper;
import dreamdev.moniepoint.utils.Validator;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation of {@link VoterService}.
 *
 * <p>Handles all voter-related business logic including validation,
 * password hashing, duplicate detection, and authentication.</p>
 */
public class VoterServiceImpl implements VoterService {

    private final VoterRepository voterRepository;

    public VoterServiceImpl(VoterRepository voterRepository) {
        this.voterRepository = voterRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Validation order:
     * <ol>
     *   <li>All fields must be non-blank</li>
     *   <li>Email must be well-formed</li>
     *   <li>Password must meet minimum length</li>
     *   <li>Password and confirm-password must match</li>
     *   <li>Email must not already be registered</li>
     * </ol>
     */
    @Override
    public ApiResponse<VoterRegistrationResponse> registerVoter(VoterRegistrationRequest request) {
        validateRegistrationRequest(request);

        if (voterRepository.existsByEmail(request.getEmail())) {
            throw new VoterAlreadyExistsException(request.getEmail());
        }

        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());

        Voter voter = Voter.builder()
                .id(IdGenerator.generateId())
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(hashedPassword)
                .build();

        Voter savedVoter = voterRepository.save(voter);

        VoterRegistrationResponse response = Mapper.toVoterRegistrationResponse(savedVoter);
        return ApiResponse.success("Registration successful. Welcome to Dreamdev Election, " + savedVoter.getFirstName() + "!", response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses BCrypt's constant-time comparison to defend against timing attacks.</p>
     */
    @Override
    public ApiResponse<LoginResponse> loginVoter(LoginRequest request) {
        if (!Validator.isNotBlank(request.getIdentifier()) || !Validator.isNotBlank(request.getPassword())) {
            throw new ElectionAppException("Email and password are required.");
        }

        Voter voter = voterRepository.findByEmail(request.getIdentifier().trim().toLowerCase())
                .orElseThrow(InvalidLoginDetailsException::new);

        boolean passwordMatches = BCrypt.checkpw(request.getPassword(), voter.getPassword());
        if (!passwordMatches) {
            throw new InvalidLoginDetailsException();
        }

        LoginResponse response = Mapper.toVoterLoginResponse(voter);
        return ApiResponse.success("Login successful. Welcome back, " + voter.getFirstName() + "!", response);
    }

    /** {@inheritDoc} */
    @Override
    public ApiResponse<List<VoterRegistrationResponse>> getAllVoters() {
        List<VoterRegistrationResponse> voters = voterRepository.findAll()
                .stream()
                .map(Mapper::toVoterRegistrationResponse)
                .collect(Collectors.toList());

        return ApiResponse.success("Retrieved " + voters.size() + " registered voter(s).", voters);
    }

    // ─────────────────────────────────── Private Helpers ────────────────────────────────────

    private void validateRegistrationRequest(VoterRegistrationRequest request) {
        if (!Validator.isNotBlank(request.getFirstName())) {
            throw new ElectionAppException("First name is required.");
        }
        if (!Validator.isNotBlank(request.getLastName())) {
            throw new ElectionAppException("Last name is required.");
        }
        if (!Validator.isValidEmail(request.getEmail())) {
            throw new ElectionAppException("Please provide a valid email address.");
        }
        if (!Validator.isValidPassword(request.getPassword())) {
            throw new ElectionAppException("Password must be at least 6 characters long.");
        }
        if (!Validator.passwordsMatch(request.getPassword(), request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }
    }
}
