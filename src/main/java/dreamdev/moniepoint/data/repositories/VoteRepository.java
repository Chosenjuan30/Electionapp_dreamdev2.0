package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Vote;

import java.util.List;

public interface VoteRepository {

    Vote save(Vote vote);

    boolean hasVoterVotedInElection(String voterId, String electionId);

    List<Vote> findByElectionId(String electionId);

    List<Vote> findByVoterId(String voterId);
}
