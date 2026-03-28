package dreamdev.moniepoint.services;

import dreamdev.moniepoint.dtos.requests.AddCandidateRequest;
import dreamdev.moniepoint.dtos.requests.CreateElectionRequest;
import dreamdev.moniepoint.dtos.requests.VoteRequest;
import dreamdev.moniepoint.dtos.responses.*;

import java.util.List;

/**
 * Defines all election management and voting operations.
 */
public interface ElectionService {

    /**
     * Creates a new election (Admin only).
     *
     * @param request the election details
     * @return an ApiResponse containing the created election
     */
    ApiResponse<ElectionResponse> createElection(CreateElectionRequest request);

    /**
     * Adds a candidate to an existing election (Admin only).
     * The election must be in PENDING or ONGOING status.
     *
     * @param request the candidate details
     * @return an ApiResponse confirming the candidate was added
     */
    ApiResponse<ElectionResponse> addCandidate(AddCandidateRequest request);

    /**
     * Opens an election, allowing voters to cast ballots.
     * The election must currently be in PENDING status.
     *
     * @param electionId the ID of the election to open
     * @return an ApiResponse confirming the election is now ONGOING
     */
    ApiResponse<ElectionResponse> openElection(String electionId);

    /**
     * Closes an election, preventing further votes.
     * The election must currently be in ONGOING status.
     *
     * @param electionId the ID of the election to close
     * @return an ApiResponse confirming the election is now CLOSED
     */
    ApiResponse<ElectionResponse> closeElection(String electionId);

    /**
     * Casts a vote in an active election.
     * Enforces one-vote-per-voter-per-election.
     *
     * @param request the vote details (voter, candidate, election)
     * @return an ApiResponse with the recorded vote details
     */
    ApiResponse<VoteResponse> castVote(VoteRequest request);

    /**
     * Retrieves the live or final results for an election.
     *
     * @param electionId the election to retrieve results for
     * @return an ApiResponse containing ranked candidate results
     */
    ApiResponse<ResultResponse> getElectionResults(String electionId);

    /**
     * Returns all elections currently in the system.
     *
     * @return an ApiResponse containing the list of all elections
     */
    ApiResponse<List<ElectionResponse>> getAllElections();

    /**
     * Returns the details of a single election by ID.
     *
     * @param electionId the election's unique ID
     * @return an ApiResponse containing the election details
     */
    ApiResponse<ElectionResponse> getElectionById(String electionId);
}
