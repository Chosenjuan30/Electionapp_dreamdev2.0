package dreamdev.moniepoint.utils;

import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.Election;
import dreamdev.moniepoint.data.models.Vote;
import dreamdev.moniepoint.data.models.Voter;
import dreamdev.moniepoint.dtos.responses.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class Mapper {

    private Mapper() {}

    public static VoterRegistrationResponse toVoterRegistrationResponse(Voter voter) {
        return VoterRegistrationResponse.builder()
                .voterId(voter.getId())
                .fullName(voter.getFullName())
                .email(voter.getEmail())
                .registeredAt(voter.getRegisteredAt())
                .build();
    }

    public static LoginResponse toVoterLoginResponse(Voter voter) {
        return LoginResponse.builder()
                .userId(voter.getId())
                .fullName(voter.getFullName())
                .email(voter.getEmail())
                .role("VOTER")
                .build();
    }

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

    public static ResultResponse toResultResponse(Election election) {
        int totalVotes = election.getTotalVotes();

        List<ResultResponse.CandidateResult> results = election.getCandidates().stream()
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
