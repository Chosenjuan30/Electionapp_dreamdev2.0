package dreamdev.moniepoint;

import dreamdev.moniepoint.data.models.ElectionStatus;
import dreamdev.moniepoint.data.repositories.*;
import dreamdev.moniepoint.dtos.requests.*;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.exceptions.*;
import dreamdev.moniepoint.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ElectionService Tests")
class ElectionServiceTest {

    private ElectionService electionService;
    private String registeredVoterId;

    @BeforeEach
    void setUp() {
        VoterRepository voterRepository = new VoterRepositoryImpl();
        ElectionRepository electionRepository = new ElectionRepositoryImpl();
        VoteRepository voteRepository = new VoteRepositoryImpl();

        VoterService voterService = new VoterServiceImpl(voterRepository);
        electionService = new ElectionServiceImpl(electionRepository, voterRepository, voteRepository);

        // Register a test voter for voting tests
        ApiResponse<VoterRegistrationResponse> voterResponse = voterService.registerVoter(
                VoterRegistrationRequest.builder()
                        .firstName("Ngozi")
                        .lastName("Adeyemi")
                        .email("ngozi@dreamdev.com")
                        .password("secure123")
                        .confirmPassword("secure123")
                        .build()
        );
        registeredVoterId = voterResponse.getData().getVoterId();
    }

    // ─────────────────── Create Election ──────────────────────

    @Test
    @DisplayName("Should create an election with valid details")
    void createElection_withValidDetails_shouldSucceed() {
        ApiResponse<ElectionResponse> response = electionService.createElection(
                buildElectionRequest("Dreamdev Lead Election 2026", "Vote for the next lead.")
        );

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getTitle()).isEqualTo("Dreamdev Lead Election 2024");
        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.PENDING);
        assertThat(response.getData().getElectionId()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw when election title is blank")
    void createElection_withBlankTitle_shouldThrowElectionAppException() {
        assertThatThrownBy(() -> electionService.createElection(
                buildElectionRequest("", "Some description")
        )).isInstanceOf(ElectionAppException.class)
          .hasMessageContaining("title");
    }

    // ─────────────────── Add Candidate ────────────────────────

    @Test
    @DisplayName("Should add a candidate to a pending election")
    void addCandidate_toPendingElection_shouldSucceed() {
        String electionId = createElectionAndGetId();

        ApiResponse<ElectionResponse> response = electionService.addCandidate(
                buildCandidateRequest(electionId, "Tunde", "Bakare")
        );

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getCandidates()).hasSize(1);
        assertThat(response.getData().getCandidates().get(0).getFullName()).isEqualTo("Tunde Bakare");
    }

    @Test
    @DisplayName("Should throw when adding a candidate to a closed election")
    void addCandidate_toClosedElection_shouldThrowElectionAppException() {
        String electionId = createOpenAndCloseElection();

        assertThatThrownBy(() -> electionService.addCandidate(
                buildCandidateRequest(electionId, "Late", "Candidate")
        )).isInstanceOf(ElectionAppException.class)
          .hasMessageContaining("closed election");
    }

    @Test
    @DisplayName("Should throw when candidate is added to a non-existent election")
    void addCandidate_toNonExistentElection_shouldThrowElectionNotFoundException() {
        assertThatThrownBy(() -> electionService.addCandidate(
                buildCandidateRequest("fake-id-999", "Ghost", "Candidate")
        )).isInstanceOf(ElectionNotFoundException.class);
    }

    // ─────────────────── Open Election ────────────────────────

    @Test
    @DisplayName("Should open a PENDING election that has at least one candidate")
    void openElection_withAtLeastOneCandidate_shouldSucceed() {
        String electionId = createElectionAndGetId();
        electionService.addCandidate(buildCandidateRequest(electionId, "Bola", "Tinubu"));

        ApiResponse<ElectionResponse> response = electionService.openElection(electionId);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.ONGOING);
    }

    @Test
    @DisplayName("Should throw when opening a PENDING election with no candidates")
    void openElection_withNoCandidates_shouldThrowElectionAppException() {
        String electionId = createElectionAndGetId();

        assertThatThrownBy(() -> electionService.openElection(electionId))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("at least one candidate");
    }

    @Test
    @DisplayName("Should throw when opening an already ONGOING election")
    void openElection_alreadyOngoing_shouldThrowElectionAppException() {
        String electionId = createElectionAndGetId();
        electionService.addCandidate(buildCandidateRequest(electionId, "Cand", "One"));
        electionService.openElection(electionId);

        assertThatThrownBy(() -> electionService.openElection(electionId))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("PENDING");
    }

    // ─────────────────── Close Election ───────────────────────

    @Test
    @DisplayName("Should close an ONGOING election")
    void closeElection_ongoingElection_shouldSucceed() {
        String electionId = createElectionAndGetId();
        electionService.addCandidate(buildCandidateRequest(electionId, "Agene", "John"));
        electionService.openElection(electionId);

        ApiResponse<ElectionResponse> response = electionService.closeElection(electionId);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.CLOSED);
    }

    @Test
    @DisplayName("Should throw when closing a PENDING election")
    void closeElection_pendingElection_shouldThrowElectionAppException() {
        String electionId = createElectionAndGetId();

        assertThatThrownBy(() -> electionService.closeElection(electionId))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("ONGOING");
    }

    // ─────────────────── Cast Vote ────────────────────────────

    @Test
    @DisplayName("Should cast a vote successfully in an open election")
    void castVote_inOpenElection_shouldSucceed() {
        String electionId = createElectionAndGetId();
        String candidateId = addCandidateAndGetId(electionId, "Emeka", "Eze");
        electionService.openElection(electionId);

        ApiResponse<VoteResponse> response = electionService.castVote(
                buildVoteRequest(registeredVoterId, candidateId, electionId)
        );

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getCandidateName()).isEqualTo("Emeka Eze");
        assertThat(response.getData().getVoteId()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw when a voter votes twice in the same election")
    void castVote_votingTwice_shouldThrowVoterAlreadyVotedException() {
        String electionId = createElectionAndGetId();
        String candidateId = addCandidateAndGetId(electionId, "Solo", "Wins");
        electionService.openElection(electionId);

        electionService.castVote(buildVoteRequest(registeredVoterId, candidateId, electionId));

        assertThatThrownBy(() ->
                electionService.castVote(buildVoteRequest(registeredVoterId, candidateId, electionId))
        ).isInstanceOf(VoterAlreadyVotedException.class);
    }

    @Test
    @DisplayName("Should throw when voting in a PENDING election")
    void castVote_inPendingElection_shouldThrowElectionNotOpenException() {
        String electionId = createElectionAndGetId();
        String candidateId = addCandidateAndGetId(electionId, "Early", "Bird");

        assertThatThrownBy(() ->
                electionService.castVote(buildVoteRequest(registeredVoterId, candidateId, electionId))
        ).isInstanceOf(ElectionNotOpenException.class);
    }

    @Test
    @DisplayName("Should throw when voting in a CLOSED election")
    void castVote_inClosedElection_shouldThrowElectionNotOpenException() {
        String electionId = createOpenAndCloseElection();
        String candidateId = electionService.getElectionById(electionId)
                .getData().getCandidates().get(0).getId();

        assertThatThrownBy(() ->
                electionService.castVote(buildVoteRequest(registeredVoterId, candidateId, electionId))
        ).isInstanceOf(ElectionNotOpenException.class);
    }

    @Test
    @DisplayName("Should throw when voting for a non-existent candidate")
    void castVote_forNonExistentCandidate_shouldThrowCandidateNotFoundException() {
        String electionId = createElectionAndGetId();
        electionService.addCandidate(buildCandidateRequest(electionId, "Real", "Candidate"));
        electionService.openElection(electionId);

        assertThatThrownBy(() ->
                electionService.castVote(buildVoteRequest(registeredVoterId, "fake-candidate-id", electionId))
        ).isInstanceOf(CandidateNotFoundException.class);
    }

    // ─────────────────── Results Tests ────────────────────────

    @Test
    @DisplayName("Should return correct winner after votes are cast")
    void getElectionResults_afterVoting_shouldReturnCorrectWinner() {
        String electionId = createElectionAndGetId();
        String candidateId = addCandidateAndGetId(electionId, "Winner", "Candidate");
        addCandidateAndGetId(electionId, "Loser", "Candidate");
        electionService.openElection(electionId);

        // Cast a vote for Winner Candidate
        electionService.castVote(buildVoteRequest(registeredVoterId, candidateId, electionId));
        electionService.closeElection(electionId);

        ApiResponse<ResultResponse> response = electionService.getElectionResults(electionId);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getWinner()).isEqualTo("Winner Candidate");
        assertThat(response.getData().getTotalVotes()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should throw when fetching results of a PENDING election")
    void getElectionResults_pendingElection_shouldThrowElectionAppException() {
        String electionId = createElectionAndGetId();

        assertThatThrownBy(() -> electionService.getElectionResults(electionId))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("not available yet");
    }

    // ─────────────────── Private Helpers ──────────────────────

    private String createElectionAndGetId() {
        return electionService.createElection(
                buildElectionRequest("Test Election", "A test election.")
        ).getData().getElectionId();
    }

    private String addCandidateAndGetId(String electionId, String firstName, String lastName) {
        return electionService.addCandidate(buildCandidateRequest(electionId, firstName, lastName))
                .getData().getCandidates()
                .stream()
                .filter(c -> c.getFirstName().equals(firstName))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private String createOpenAndCloseElection() {
        String electionId = createElectionAndGetId();
        electionService.addCandidate(buildCandidateRequest(electionId, "Only", "Candidate"));
        electionService.openElection(electionId);
        electionService.closeElection(electionId);
        return electionId;
    }

    private CreateElectionRequest buildElectionRequest(String title, String description) {
        return CreateElectionRequest.builder().title(title).description(description).build();
    }

    private AddCandidateRequest buildCandidateRequest(String electionId, String firstName, String lastName) {
        return AddCandidateRequest.builder()
                .electionId(electionId)
                .firstName(firstName)
                .lastName(lastName)
                .party("Dreamdev Party")
                .position("Lead Developer")
                .manifesto("I will write clean code always.")
                .build();
    }

    private VoteRequest buildVoteRequest(String voterId, String candidateId, String electionId) {
        return VoteRequest.builder()
                .voterId(voterId)
                .candidateId(candidateId)
                .electionId(electionId)
                .build();
    }
}
