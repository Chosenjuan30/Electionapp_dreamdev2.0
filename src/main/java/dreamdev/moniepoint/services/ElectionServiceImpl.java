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

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation of {@link ElectionService}.
 *
 * <p>Orchestrates all election lifecycle operations, candidate management,
 * voting enforcement, and results computation.</p>
 */
public class ElectionServiceImpl implements ElectionService {

    private final ElectionRepository electionRepository;
    private final VoterRepository voterRepository;
    private final VoteRepository voteRepository;

    public ElectionServiceImpl(ElectionRepository electionRepository,
                               VoterRepository voterRepository,
                               VoteRepository voteRepository) {
        this.electionRepository = electionRepository;
        this.voterRepository = voterRepository;
        this.voteRepository = voteRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Both title and description are required and must be non-blank.</p>
     */
    @Override
    public ApiResponse<ElectionResponse> createElection(CreateElectionRequest request) {
        if (!Validator.isNotBlank(request.getTitle())) {
            throw new ElectionAppException("Election title is required.");
        }
        if (!Validator.isNotBlank(request.getDescription())) {
            throw new ElectionAppException("Election description is required.");
        }

        Election election = Election.builder()
                .id(IdGenerator.generateId())
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .status(ElectionStatus.PENDING)
                .build();

        Election savedElection = electionRepository.save(election);
        ElectionResponse response = Mapper.toElectionResponse(savedElection);

        return ApiResponse.success(
                "Election '" + savedElection.getTitle() + "' created successfully.",
                response
        );
    }

    /**
     * {@inheritDoc}
     *
     * <p>Candidates can only be added to elections that are PENDING or ONGOING.
     * A closed election cannot receive new candidates.</p>
     */
    @Override
    public ApiResponse<ElectionResponse> addCandidate(AddCandidateRequest request) {
        Election election = findElectionOrThrow(request.getElectionId());

        if (election.isClosed()) {
            throw new ElectionAppException(
                    "Cannot add candidates to a closed election: '" + election.getTitle() + "'."
            );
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

        ElectionResponse response = Mapper.toElectionResponse(election);
        return ApiResponse.success(
                "Candidate '" + candidate.getFullName() + "' added to election '" + election.getTitle() + "'.",
                response
        );
    }

    /**
     * {@inheritDoc}
     *
     * <p>An election must have at least one candidate before it can be opened.</p>
     */
    @Override
    public ApiResponse<ElectionResponse> openElection(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() != ElectionStatus.PENDING) {
            throw new ElectionAppException(
                    "Only PENDING elections can be opened. Current status: " + election.getStatus() + "."
            );
        }
        if (election.getCandidates().isEmpty()) {
            throw new ElectionAppException(
                    "Election '" + election.getTitle() + "' must have at least one candidate before it can be opened."
            );
        }

        election.setStatus(ElectionStatus.ONGOING);
        electionRepository.save(election);

        ElectionResponse response = Mapper.toElectionResponse(election);
        return ApiResponse.success(
                "Election '" + election.getTitle() + "' is now OPEN. Voters can begin casting their ballots.",
                response
        );
    }

    /**
     * {@inheritDoc}
     *
     * <p>Only ONGOING elections can be closed.</p>
     */
    @Override
    public ApiResponse<ElectionResponse> closeElection(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() != ElectionStatus.ONGOING) {
            throw new ElectionAppException(
                    "Only ONGOING elections can be closed. Current status: " + election.getStatus() + "."
            );
        }

        election.setStatus(ElectionStatus.CLOSED);
        electionRepository.save(election);

        ElectionResponse response = Mapper.toElectionResponse(election);
        return ApiResponse.success(
                "Election '" + election.getTitle() + "' is now CLOSED. No further votes will be accepted.",
                response
        );
    }

    /**
     * {@inheritDoc}
     *
     * <p>Voting rules enforced:
     * <ol>
     *   <li>The election must be ONGOING</li>
     *   <li>The voter must exist</li>
     *   <li>The voter must not have already voted in this election</li>
     *   <li>The candidate must belong to this election</li>
     * </ol>
     */
    @Override
    public ApiResponse<VoteResponse> castVote(VoteRequest request) {
        Election election = findElectionOrThrow(request.getElectionId());

        if (!election.isOpen()) {
            throw new ElectionNotOpenException(election.getTitle(), election.getStatus());
        }

        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new VoterNotFoundException(request.getVoterId()));

        boolean alreadyVoted = voteRepository.hasVoterVotedInElection(voter.getId(), election.getId());
        if (alreadyVoted) {
            throw new VoterAlreadyVotedException(voter.getFullName(), election.getTitle());
        }

        Candidate candidate = election.getCandidates()
                .stream()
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

        VoteResponse response = Mapper.toVoteResponse(vote, voter, candidate, election);
        return ApiResponse.success(
                "Vote cast successfully! You voted for " + candidate.getFullName() + ".",
                response
        );
    }

    /** {@inheritDoc} */
    @Override
    public ApiResponse<ResultResponse> getElectionResults(String electionId) {
        Election election = findElectionOrThrow(electionId);

        if (election.getStatus() == ElectionStatus.PENDING) {
            throw new ElectionAppException(
                    "Results are not available yet. The election '" + election.getTitle() + "' has not started."
            );
        }

        ResultResponse results = Mapper.toResultResponse(election);
        String statusLabel = election.isClosed() ? "Final" : "Live";
        return ApiResponse.success(
                statusLabel + " results for election: '" + election.getTitle() + "'.",
                results
        );
    }

    /** {@inheritDoc} */
    @Override
    public ApiResponse<List<ElectionResponse>> getAllElections() {
        List<ElectionResponse> elections = electionRepository.findAll()
                .stream()
                .map(Mapper::toElectionResponse)
                .collect(Collectors.toList());

        return ApiResponse.success("Retrieved " + elections.size() + " election(s).", elections);
    }

    /** {@inheritDoc} */
    @Override
    public ApiResponse<ElectionResponse> getElectionById(String electionId) {
        Election election = findElectionOrThrow(electionId);
        return ApiResponse.success("Election details retrieved.", Mapper.toElectionResponse(election));
    }

    // ─────────────────────────────────── Private Helpers ────────────────────────────────────

    private Election findElectionOrThrow(String electionId) {
        return electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException(electionId));
    }

    private void validateCandidateRequest(AddCandidateRequest request) {
        if (!Validator.isNotBlank(request.getFirstName())) {
            throw new ElectionAppException("Candidate first name is required.");
        }
        if (!Validator.isNotBlank(request.getLastName())) {
            throw new ElectionAppException("Candidate last name is required.");
        }
        if (!Validator.isNotBlank(request.getParty())) {
            throw new ElectionAppException("Candidate party is required.");
        }
        if (!Validator.isNotBlank(request.getPosition())) {
            throw new ElectionAppException("Candidate position is required.");
        }
        if (!Validator.isNotBlank(request.getManifesto())) {
            throw new ElectionAppException("Candidate manifesto is required.");
        }
    }
}
