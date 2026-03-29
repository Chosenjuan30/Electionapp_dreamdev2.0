package dreamdev.moniepoint;

import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.ElectionStatus;
import dreamdev.moniepoint.data.repositories.*;
import dreamdev.moniepoint.dtos.requests.*;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.exceptions.*;
import dreamdev.moniepoint.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ElectionService Tests")
class ElectionServiceTest {

    private ElectionService electionService;
    private VoterService voterService;
    private String registeredVoterId;

    @BeforeEach
    void setUp() {
        VoterRepository voterRepository       = new VoterRepositoryImpl();
        ElectionRepository electionRepository = new ElectionRepositoryImpl();
        VoteRepository voteRepository         = new VoteRepositoryImpl();

        voterService    = new VoterServiceImpl(voterRepository);
        electionService = new ElectionServiceImpl(electionRepository, voterRepository, voteRepository);

        registeredVoterId = voterService.registerVoter(
                VoterRegistrationRequest.builder()
                        .firstName("Ngozi").lastName("Adeyemi")
                        .email("ngozi@dreamdev.com")
                        .password("secure123").confirmPassword("secure123")
                        .build()
        ).getData().getVoterId();
    }

    @Test
    @DisplayName("Should create an election successfully")
    void createElection_validDetails_shouldSucceed() {
        ApiResponse<ElectionResponse> response = electionService.createElection(
                buildElectionRequest("Dreamdev Lead 2024", "Vote for the next lead."));

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getTitle()).isEqualTo("Dreamdev Lead 2024");
        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.PENDING);
    }

    @Test
    @DisplayName("Should throw when election title is blank")
    void createElection_blankTitle_shouldThrow() {
        assertThatThrownBy(() ->
                electionService.createElection(buildElectionRequest("", "Some description"))
        ).isInstanceOf(ElectionAppException.class);
    }

    @Test
    @DisplayName("Should add a candidate to a pending election")
    void addCandidate_toPendingElection_shouldSucceed() {
        String electionId = createElection();

        ApiResponse<ElectionResponse> response = electionService.addCandidate(
                electionId, buildCandidateRequest("Tunde", "Bakare"));

        assertThat(response.getData().getCandidates()).hasSize(1);
        assertThat(response.getData().getCandidates().get(0).getFullName()).isEqualTo("Tunde Bakare");
    }

    @Test
    @DisplayName("Should throw when adding candidate to a closed election")
    void addCandidate_toClosedElection_shouldThrow() {
        String electionId = createOpenAndClose();

        assertThatThrownBy(() ->
                electionService.addCandidate(electionId, buildCandidateRequest("Late", "Entry"))
        ).isInstanceOf(ElectionAppException.class)
         .hasMessageContaining("closed election");
    }

    @Test
    @DisplayName("Should open an election that has at least one candidate")
    void openElection_withCandidates_shouldSucceed() {
        String electionId = createElection();
        electionService.addCandidate(electionId, buildCandidateRequest("Bola", "Tinubu"));

        ApiResponse<ElectionResponse> response = electionService.openElection(electionId);

        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.ONGOING);
    }

    @Test
    @DisplayName("Should throw when opening election with no candidates")
    void openElection_noCandidates_shouldThrow() {
        String electionId = createElection();

        assertThatThrownBy(() -> electionService.openElection(electionId))
                .isInstanceOf(ElectionAppException.class)
                .hasMessageContaining("at least one candidate");
    }

    @Test
    @DisplayName("Should close an ongoing election")
    void closeElection_ongoingElection_shouldSucceed() {
        String electionId = createElection();
        electionService.addCandidate(electionId, buildCandidateRequest("Alpha", "Candidate"));
        electionService.openElection(electionId);

        ApiResponse<ElectionResponse> response = electionService.closeElection(electionId);

        assertThat(response.getData().getStatus()).isEqualTo(ElectionStatus.CLOSED);
    }

    @Test
    @DisplayName("Should cast a vote successfully in an open election")
    void castVote_inOpenElection_shouldSucceed() {
        String electionId   = createElection();
        String candidateId  = addCandidateAndGetId(electionId, "Emeka", "Eze");
        electionService.openElection(electionId);

        ApiResponse<VoteResponse> response = electionService.castVote(
                VoteRequest.builder()
                        .voterId(registeredVoterId)
                        .candidateId(candidateId)
                        .electionId(electionId)
                        .build());

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getCandidateName()).isEqualTo("Emeka Eze");
    }

    @Test
    @DisplayName("Should throw when a voter votes twice in the same election")
    void castVote_twice_shouldThrow() {
        String electionId  = createElection();
        String candidateId = addCandidateAndGetId(electionId, "Solo", "Wins");
        electionService.openElection(electionId);

        VoteRequest voteRequest = VoteRequest.builder()
                .voterId(registeredVoterId).candidateId(candidateId).electionId(electionId).build();

        electionService.castVote(voteRequest);

        assertThatThrownBy(() -> electionService.castVote(voteRequest))
                .isInstanceOf(VoterAlreadyVotedException.class);
    }

    @Test
    @DisplayName("Should throw when voting in a closed election")
    void castVote_inClosedElection_shouldThrow() {
        String electionId  = createOpenAndClose();
        String candidateId = electionService.getElectionById(electionId)
                .getData().getCandidates().get(0).getId();

        assertThatThrownBy(() ->
                electionService.castVote(VoteRequest.builder()
                        .voterId(registeredVoterId).candidateId(candidateId).electionId(electionId).build())
        ).isInstanceOf(ElectionNotOpenException.class);
    }

    @Test
    @DisplayName("Should return correct winner after votes are cast")
    void getElectionResults_shouldReturnCorrectWinner() {
        String electionId  = createElection();
        String candidateId = addCandidateAndGetId(electionId, "Winner", "Candidate");
        addCandidateAndGetId(electionId, "Loser", "Candidate");
        electionService.openElection(electionId);

        electionService.castVote(VoteRequest.builder()
                .voterId(registeredVoterId).candidateId(candidateId).electionId(electionId).build());
        electionService.closeElection(electionId);

        ApiResponse<ResultResponse> response = electionService.getElectionResults(electionId);

        assertThat(response.getData().getWinner()).isEqualTo("Winner Candidate");
        assertThat(response.getData().getTotalVotes()).isEqualTo(1);
    }

    // ─────────────────── Helpers ───────────────────

    private String createElection() {
        return electionService.createElection(
                buildElectionRequest("Test Election", "A test.")).getData().getElectionId();
    }

    private String addCandidateAndGetId(String electionId, String first, String last) {
        return electionService.addCandidate(electionId, buildCandidateRequest(first, last))
                .getData().getCandidates().stream()
                .filter(c -> c.getFirstName().equals(first))
                .findFirst().map(Candidate::getId).orElseThrow();
    }

    private String createOpenAndClose() {
        String id = createElection();
        electionService.addCandidate(id, buildCandidateRequest("Only", "One"));
        electionService.openElection(id);
        electionService.closeElection(id);
        return id;
    }

    private CreateElectionRequest buildElectionRequest(String title, String desc) {
        return CreateElectionRequest.builder().title(title).description(desc).build();
    }

    private AddCandidateRequest buildCandidateRequest(String first, String last) {
        return AddCandidateRequest.builder()
                .firstName(first).lastName(last)
                .party("Dreamdev Party").position("Lead Developer")
                .manifesto("Clean code every day.")
                .build();
    }
}
