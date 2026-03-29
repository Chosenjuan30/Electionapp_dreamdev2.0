package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.AddCandidateRequest;
import dreamdev.moniepoint.dtos.requests.CreateElectionRequest;
import dreamdev.moniepoint.dtos.requests.VoteRequest;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.services.ElectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for all election management and voting endpoints.
 *
 * <p>Delegates entirely to {@link ElectionService} — contains zero business logic.
 * All exceptions are handled centrally by {@code GlobalExceptionHandler}.</p>
 *
 * <pre>
 *   POST  /api/elections                       → Create a new election
 *   GET   /api/elections                       → Get all elections
 *   GET   /api/elections/{id}                  → Get a single election
 *   POST  /api/elections/{id}/candidates       → Add a candidate to an election
 *   PUT   /api/elections/{id}/open             → Open election for voting
 *   PUT   /api/elections/{id}/close            → Close election
 *   POST  /api/elections/vote                  → Cast a vote
 *   GET   /api/elections/{id}/results          → View election results
 * </pre>
 */
@RestController
@RequestMapping("/api/elections")
public class ElectionController {

    private final ElectionService electionService;

    @Autowired
    public ElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    /**
     * POST /api/elections
     *
     * Request body:
     * {
     *   "title": "Dreamdev Lead Election 2024",
     *   "description": "Vote for the next Dreamdev lead."
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ElectionResponse>> createElection(
            @RequestBody CreateElectionRequest request) {

        ApiResponse<ElectionResponse> response = electionService.createElection(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/elections
     *
     * Returns all elections regardless of status.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ElectionResponse>>> getAllElections() {
        ApiResponse<List<ElectionResponse>> response = electionService.getAllElections();
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/elections/{id}
     *
     * Returns a single election by its unique ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ElectionResponse>> getElectionById(
            @PathVariable String id) {

        ApiResponse<ElectionResponse> response = electionService.getElectionById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/elections/{id}/candidates
     *
     * Request body:
     * {
     *   "firstName": "Tunde",
     *   "lastName": "Bakare",
     *   "party": "Dreamdev Party",
     *   "position": "Lead Developer",
     *   "manifesto": "I will write clean code always."
     * }
     */
    @PostMapping("/{id}/candidates")
    public ResponseEntity<ApiResponse<ElectionResponse>> addCandidate(
            @PathVariable String id,
            @RequestBody AddCandidateRequest request) {

        ApiResponse<ElectionResponse> response = electionService.addCandidate(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PUT /api/elections/{id}/open
     *
     * Opens the election for voting. No request body needed.
     */
    @PutMapping("/{id}/open")
    public ResponseEntity<ApiResponse<ElectionResponse>> openElection(
            @PathVariable String id) {

        ApiResponse<ElectionResponse> response = electionService.openElection(id);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/elections/{id}/close
     *
     * Closes the election. No request body needed.
     */
    @PutMapping("/{id}/close")
    public ResponseEntity<ApiResponse<ElectionResponse>> closeElection(
            @PathVariable String id) {

        ApiResponse<ElectionResponse> response = electionService.closeElection(id);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/elections/vote
     *
     * Request body:
     * {
     *   "voterId": "voter-uuid-here",
     *   "candidateId": "candidate-uuid-here",
     *   "electionId": "election-uuid-here"
     * }
     */
    @PostMapping("/vote")
    public ResponseEntity<ApiResponse<VoteResponse>> castVote(
            @RequestBody VoteRequest request) {

        ApiResponse<VoteResponse> response = electionService.castVote(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/elections/{id}/results
     *
     * Returns ranked results. Available for ONGOING and CLOSED elections only.
     */
    @GetMapping("/{id}/results")
    public ResponseEntity<ApiResponse<ResultResponse>> getElectionResults(
            @PathVariable String id) {

        ApiResponse<ResultResponse> response = electionService.getElectionResults(id);
        return ResponseEntity.ok(response);
    }
}
