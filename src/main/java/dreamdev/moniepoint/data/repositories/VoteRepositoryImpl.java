package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Vote;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link VoteRepository}.
 */
public class VoteRepositoryImpl implements VoteRepository {

    private final Map<String, Vote> store = new HashMap<>();

    @Override
    public Vote save(Vote vote) {
        store.put(vote.getId(), vote);
        return vote;
    }

    @Override
    public boolean hasVoterVotedInElection(String voterId, String electionId) {
        return store.values()
                .stream()
                .anyMatch(vote ->
                        vote.getVoterId().equals(voterId) &&
                        vote.getElectionId().equals(electionId)
                );
    }

    @Override
    public List<Vote> findByElectionId(String electionId) {
        return store.values()
                .stream()
                .filter(vote -> vote.getElectionId().equals(electionId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Vote> findByVoterId(String voterId) {
        return store.values()
                .stream()
                .filter(vote -> vote.getVoterId().equals(voterId))
                .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return store.size();
    }
}
