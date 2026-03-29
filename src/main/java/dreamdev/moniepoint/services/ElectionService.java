package dreamdev.moniepoint.services;

import dreamdev.moniepoint.dtos.requests.AddCandidateRequest;
import dreamdev.moniepoint.dtos.requests.CreateElectionRequest;
import dreamdev.moniepoint.dtos.requests.VoteRequest;
import dreamdev.moniepoint.dtos.responses.*;

import java.util.List;

public interface ElectionService {

    ApiResponse<ElectionResponse> createElection(CreateElectionRequest request);

    ApiResponse<ElectionResponse> addCandidate(String electionId, AddCandidateRequest request);

    ApiResponse<ElectionResponse> openElection(String electionId);

    ApiResponse<ElectionResponse> closeElection(String electionId);

    ApiResponse<VoteResponse> castVote(VoteRequest request);

    ApiResponse<ResultResponse> getElectionResults(String electionId);

    ApiResponse<List<ElectionResponse>> getAllElections();

    ApiResponse<ElectionResponse> getElectionById(String electionId);
}
