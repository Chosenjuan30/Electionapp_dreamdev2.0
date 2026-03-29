package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Vote;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class VoteRepositoryImpl implements VoteRepository {

    private final Map<String, Vote> store = new HashMap<>();

    @Override
    public Vote save(Vote vote) {
        store.put(vote.getId(), vote);
        return vote;
    }

    @Override
    public boolean hasVoterVotedInElection(String voterId, String electionId) {
        return store.values().stream()
                .anyMatch(v -> v.getVoterId().equals(voterId) && v.getElectionId().equals(electionId));
    }

    @Override
    public List<Vote> findByElectionId(String electionId) {
        return store.values().stream()
                .filter(v -> v.getElectionId().equals(electionId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Vote> findByVoterId(String voterId) {
        return store.values().stream()
                .filter(v -> v.getVoterId().equals(voterId))
                .collect(Collectors.toList());
    }
}
