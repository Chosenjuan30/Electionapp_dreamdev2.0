package dreamdev.moniepoint.controllers;

import dreamdev.moniepoint.dtos.requests.AddCandidateRequest;
import dreamdev.moniepoint.dtos.requests.CreateElectionRequest;
import dreamdev.moniepoint.dtos.requests.VoteRequest;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.services.ElectionService;

import java.util.List;

/**
 * Controller layer for all election and voting operations.
 *
 * <p>Delegates entirely to {@link ElectionService}, maintaining a strict
 * separation between the console UI and business logic.</p>
 */
public class ElectionController {

    private final ElectionService electionService;

    public ElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    /**
     * Handles election creation (Admin only).
     *
     * @param request the election details
     * @return the created election wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ElectionResponse> createElection(CreateElectionRequest request) {
        return electionService.createElection(request);
    }

    /**
     * Handles adding a candidate to an election (Admin only).
     *
     * @param request the candidate details
     * @return the updated election wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ElectionResponse> addCandidate(AddCandidateRequest request) {
        return electionService.addCandidate(request);
    }

    /**
     * Opens an election for voting (Admin only).
     *
     * @param electionId the election to open
     * @return the updated election wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ElectionResponse> openElection(String electionId) {
        return electionService.openElection(electionId);
    }

    /**
     * Closes an election (Admin only).
     *
     * @param electionId the election to close
     * @return the updated election wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ElectionResponse> closeElection(String electionId) {
        return electionService.closeElection(electionId);
    }

    /**
     * Handles a voter casting their ballot.
     *
     * @param request the vote details
     * @return the vote confirmation wrapped in an {@link ApiResponse}
     */
    public ApiResponse<VoteResponse> castVote(VoteRequest request) {
        return electionService.castVote(request);
    }

    /**
     * Retrieves live or final results for an election.
     *
     * @param electionId the election to fetch results for
     * @return ranked results wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ResultResponse> getElectionResults(String electionId) {
        return electionService.getElectionResults(electionId);
    }

    /**
     * Retrieves all elections.
     *
     * @return list of all elections wrapped in an {@link ApiResponse}
     */
    public ApiResponse<List<ElectionResponse>> getAllElections() {
        return electionService.getAllElections();
    }

    /**
     * Retrieves a single election by ID.
     *
     * @param electionId the election ID
     * @return the election details wrapped in an {@link ApiResponse}
     */
    public ApiResponse<ElectionResponse> getElectionById(String electionId) {
        return electionService.getElectionById(electionId);
    }
}
