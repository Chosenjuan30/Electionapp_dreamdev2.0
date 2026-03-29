package dreamdev.moniepoint.services;

import dreamdev.moniepoint.data.models.*;
import dreamdev.moniepoint.data.repositories.ElectionRepository;
import dreamdev.moniepoint.data.repositories.VoteRepository;
import dreamdev.moniepoint.data.repositories.VoterRepository;
import dreamdev.moniepoint.dtos.requests.AddCandidateRequest;
import dreamdev.moniepoint.dtos.requests.CreateElectionRequest;
import dreamdev.moniepoint.dtos.requests.VoteRequest;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.exceptions.*;
import dreamdev.moniepoint.utils.IdGenerator;
import dreamdev.moniepoint.utils.Mapper;
import dreamdev.moniepoint.utils.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ElectionService}.
 *
 * <p>Orchestrates the full election lifecycle:
 * creation → candidate registration → opening → voting → closing → results.</p>
 */
@Service
public class ElectionServiceImpl implements ElectionService {

    private final ElectionRepository electionRepository;
    private final VoterRepository voterRepository;
    private final VoteRepository voteRepository;

    @Autowired
    public ElectionServiceImpl(ElectionRepository electionRepository,
                               VoterRepository voterRepository,
                               VoteRepository voteRepository) {
        this.electionRepository = electionRepository;
        this.voterRepository    = voterRepository;
        this.voteRepository     = voteRepository;
    }

    /**
     * Creates a new election with PENDING status.
     * Both title and description are required.
     */
    @Override
    public ApiResponse<ElectionResponse> createElection(CreateElectionRequest request) {
        if (Validator.isNotBlank(request.getTitle())) {
            throw new ElectionAppException("Election title is required.");
        }
        if (Validator.isNotBlank(request.getDescription())) {
            throw new ElectionAppException("Election description is required.");
        }

        Election election = Election.builder()
                .id(IdGenerator.generateId())
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .status(ElectionStatus.PENDING)
                .build();

        Election saved = electionRepository.save(election);

        return ApiResponse.success(
                "Election '" + saved.getTitle() + "' created successfully.",
                Mapper.toElectionResponse(saved)
        );
    }

    /**
     * Adds a candidate to an existing election.
     * Candidates cannot be added to a CLOSED election.
     */
    @Override
    public ApiResponse<ElectionResponse> addCandidate(String electionId, AddCandidateRequest request) {
        Election election = findElectionOrThrow(electionId);

        if (election.isClosed()) {
            throw new ElectionAppException(
                    "Cannot add candidates to a closed election: '" + election.getTitle() + "'.");
        }

        validateCandidateRequest(request);

        Candidate candidate = Candidate.builder()
                .id(IdGenerator.generateId())
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .party(request.getParty().trim())
                .position(request.getPosition().trim())
                .manifesto(request.getManifesto().trim())
                .build();

        election.getCandidates().add(candidate);
        electionRepository.save(election);

        return ApiResponse.success(
                "Candidate '" + candidate.getFullName() + "' added successfully.",
                Mapper.toElectionResponse(election)
        );
    }

    /**
     * Opens a PENDING election for voting.
     * The election must have at least one candidate before it can be opened.
     */
    @Override
    public ApiResponse<ElectionResponse> openElection(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() != ElectionStatus.PENDING) {
            throw new ElectionAppException(
                    "Only PENDING elections can be opened. Current status: " + election.getStatus() + ".");
        }
        if (election.getCandidates().isEmpty()) {
            throw new ElectionAppException(
                    "Election '" + election.getTitle() + "' must have at least one candidate before opening.");
        }

        election.setStatus(ElectionStatus.ONGOING);
        electionRepository.save(election);

        return ApiResponse.success(
                "Election '" + election.getTitle() + "' is now OPEN. Voters can cast their ballots.",
                Mapper.toElectionResponse(election)
        );
    }

    /**
     * Closes an ONGOING election. No further votes can be cast after closing.
     */
    @Override
    public ApiResponse<ElectionResponse> closeElection(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() != ElectionStatus.ONGOING) {
            throw new ElectionAppException(
                    "Only ONGOING elections can be closed. Current status: " + election.getStatus() + ".");
        }

        election.setStatus(ElectionStatus.CLOSED);
        electionRepository.save(election);

        return ApiResponse.success(
                "Election '" + election.getTitle() + "' is now CLOSED.",
                Mapper.toElectionResponse(election)
        );
    }

    /**
     * Casts a vote for a candidate in an open election.
     * Enforces:
     * - Election must be ONGOING
     * - Voter must exist
     * - Voter must not have already voted in this election
     * - Candidate must belong to this election
     */
    @Override
    public ApiResponse<VoteResponse> castVote(VoteRequest request) {
        Election election = findElectionOrThrow(request.getElectionId());

        if (!election.isOpen()) {
            throw new ElectionNotOpenException(election.getTitle(), election.getStatus());
        }

        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new VoterNotFoundException(request.getVoterId()));

        if (voteRepository.hasVoterVotedInElection(voter.getId(), election.getId())) {
            throw new VoterAlreadyVotedException(voter.getFullName(), election.getTitle());
        }

        Candidate candidate = election.getCandidates().stream()
                .filter(c -> c.getId().equals(request.getCandidateId()))
                .findFirst()
                .orElseThrow(() -> new CandidateNotFoundException(request.getCandidateId()));

        candidate.incrementVoteCount();

        Vote vote = Vote.builder()
                .id(IdGenerator.generateId())
                .voterId(voter.getId())
                .candidateId(candidate.getId())
                .electionId(election.getId())
                .build();

        election.getVotes().add(vote);
        voteRepository.save(vote);
        electionRepository.save(election);

        voter.setHasVoted(true);
        voterRepository.save(voter);

        return ApiResponse.success(
                "Vote cast successfully! You voted for " + candidate.getFullName() + ".",
                Mapper.toVoteResponse(vote, voter, candidate, election)
        );
    }


    @Override
    public ApiResponse<ResultResponse> getElectionResults(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() == ElectionStatus.PENDING) {
            throw new ElectionAppException(
                    "Results are not available yet. Election '" + election.getTitle() + "' has not started.");
        }

        String label = election.isClosed() ? "Final" : "Live";

        return ApiResponse.success(
                label + " results for: '" + election.getTitle() + "'.",
                Mapper.toResultResponse(election)
        );
    }


    @Override
    public ApiResponse<List<ElectionResponse>> getAllElections() {
        List<ElectionResponse> elections = electionRepository.findAll().stream()
                .map(Mapper::toElectionResponse)
                .collect(Collectors.toList());

        return ApiResponse.success("Retrieved " + elections.size() + " election(s).", elections);
    }


    @Override
    public ApiResponse<ElectionResponse> getElectionById(String electionId) {
        return ApiResponse.success(
                "Election retrieved.",
                Mapper.toElectionResponse(findElectionOrThrow(electionId))
        );
    }


    private Election findElectionOrThrow(String electionId) {
        return electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException(electionId));
    }

    private void validateCandidateRequest(AddCandidateRequest request) {
        if (Validator.isNotBlank(request.getFirstName())) throw new ElectionAppException("Candidate first name is required.");
        if (Validator.isNotBlank(request.getLastName()))  throw new ElectionAppException("Candidate last name is required.");
        if (Validator.isNotBlank(request.getParty()))     throw new ElectionAppException("Candidate party is required.");
        if (Validator.isNotBlank(request.getPosition()))  throw new ElectionAppException("Candidate position is required.");
        if (Validator.isNotBlank(request.getManifesto())) throw new ElectionAppException("Candidate manifesto is required.");
    }
}
