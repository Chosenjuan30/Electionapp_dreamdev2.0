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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link VoterService}.
 *
 * <p>Handles voter registration, authentication, and retrieval.
 * Passwords are hashed with BCrypt before storage — never stored in plain text.</p>
 */
@Service
public class VoterServiceImpl implements VoterService {

    private final VoterRepository voterRepository;

    @Autowired
    public VoterServiceImpl(VoterRepository voterRepository) {
        this.voterRepository = voterRepository;
    }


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

        return ApiResponse.success(
                "Registration successful. Welcome, " + savedVoter.getFirstName() + "!",
                Mapper.toVoterRegistrationResponse(savedVoter)
        );
    }

    /**
     * Authenticates a voter using their email and password.
     * Uses BCrypt constant-time comparison to prevent timing attacks.
     */
    @Override
    public ApiResponse<LoginResponse> loginVoter(LoginRequest request) {
        if (Validator.isNotBlank(request.getEmail()) || Validator.isNotBlank(request.getPassword())) {
            throw new ElectionAppException("Email and password are required.");
        }

        Voter voter = voterRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(InvalidLoginDetailsException::new);

        if (!BCrypt.checkpw(request.getPassword(), voter.getPassword())) {
            throw new InvalidLoginDetailsException();
        }

        return ApiResponse.success(
                "Login successful. Welcome back, " + voter.getFirstName() + "!",
                Mapper.toVoterLoginResponse(voter)
        );
    }


    @Override
    public ApiResponse<List<VoterRegistrationResponse>> getAllVoters() {
        List<VoterRegistrationResponse> voters = voterRepository.findAll()
                .stream()
                .map(Mapper::toVoterRegistrationResponse)
                .collect(Collectors.toList());

        return ApiResponse.success("Retrieved " + voters.size() + " registered voter(s).", voters);
    }


    private void validateRegistrationRequest(VoterRegistrationRequest request) {
        if (Validator.isNotBlank(request.getFirstName())) {
            throw new ElectionAppException("First name is required.");
        }
        if (Validator.isNotBlank(request.getLastName())) {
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
