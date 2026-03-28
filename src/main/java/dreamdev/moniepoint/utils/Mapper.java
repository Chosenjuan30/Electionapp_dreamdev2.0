package dreamdev.moniepoint.utils;

import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.Election;
import dreamdev.moniepoint.data.models.Vote;
import dreamdev.moniepoint.data.models.Voter;
import dreamdev.moniepoint.dtos.responses.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static dreamdev.moniepoint.dtos.responses.VoterRegistrationResponse.*;

/**
 * Central mapping utility that converts domain models to response DTOs.
 *
 * <p>Keeping all mapping logic here ensures the service layer stays clean
 * and transformations remain consistent and testable.</p>
 */
public final class Mapper {

    /** Utility class — no instances allowed. */
    private Mapper() {}

    /**
     * Maps a {@link Voter} domain object to a {@link VoterRegistrationResponse}.
     *
     * @param voter the saved voter
     * @return the registration response DTO
     */
    public static VoterRegistrationResponse toVoterRegistrationResponse(Voter voter) {
        return builder()
                .voterId(voter.getId())
                .fullName(voter.getFullName())
                .email(voter.getEmail())
                .registeredAt(voter.getRegisteredAt())
                .build();
    }

    /**
     * Maps a {@link Voter} to a {@link LoginResponse} with role "VOTER".
     *
     * @param voter the authenticated voter
     * @return the login response DTO
     */
    public static LoginResponse toVoterLoginResponse(Voter voter) {
        return LoginResponse.builder()
                .userId(voter.getId())
                .fullName(voter.getFullName())
                .email(voter.getEmail())
                .role("VOTER")
                .build();
    }

    /**
     * Maps an {@link Election} to an {@link ElectionResponse}.
     *
     * @param election the election domain object
     * @return the election response DTO
     */
    public static ElectionResponse toElectionResponse(Election election) {
        return ElectionResponse.builder()
                .electionId(election.getId())
                .title(election.getTitle())
                .description(election.getDescription())
                .status(election.getStatus())
                .candidates(election.getCandidates())
                .totalVotes(election.getTotalVotes())
                .createdAt(election.getCreatedAt())
                .build();
    }

    /**
     * Maps a {@link Vote}, together with its related voter, candidate, and election,
     * into a {@link VoteResponse}.
     *
     * @param vote      the recorded vote
     * @param voter     the voter who cast the ballot
     * @param candidate the candidate who received the vote
     * @param election  the election in which the vote was cast
     * @return the vote response DTO
     */
    public static VoteResponse toVoteResponse(Vote vote, Voter voter,
                                              Candidate candidate, Election election) {
        return VoteResponse.builder()
                .voteId(vote.getId())
                .voterName(voter.getFullName())
                .candidateName(candidate.getFullName())
                .electionTitle(election.getTitle())
                .votedAt(vote.getVotedAt())
                .build();
    }

    /**
     * Builds a {@link ResultResponse} for an election, sorting candidates
     * by vote count in descending order and calculating each candidate's percentage.
     *
     * @param election the election to compute results for
     * @return the fully populated result response DTO
     */
    public static ResultResponse toResultResponse(Election election) {
        int totalVotes = election.getTotalVotes();

        List<ResultResponse.CandidateResult> results = election.getCandidates()
                .stream()
                .sorted(Comparator.comparingInt(Candidate::getVoteCount).reversed())
                .map(candidate -> {
                    double percentage = totalVotes > 0
                            ? Math.round((candidate.getVoteCount() * 100.0 / totalVotes) * 100.0) / 100.0
                            : 0.0;

                    return ResultResponse.CandidateResult.builder()
                            .candidateId(candidate.getId())
                            .candidateName(candidate.getFullName())
                            .party(candidate.getParty())
                            .position(candidate.getPosition())
                            .voteCount(candidate.getVoteCount())
                            .percentage(percentage)
                            .build();
                })
                .collect(Collectors.toList());

        String winner = results.isEmpty() ? "No candidates" : results.get(0).getCandidateName();

        return ResultResponse.builder()
                .electionId(election.getId())
                .electionTitle(election.getTitle())
                .results(results)
                .winner(winner)
                .totalVotes(totalVotes)
                .build();
    }
}
