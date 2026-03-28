package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Vote;

import java.util.List;
import java.util.Optional;

/**
 * Contract for all Vote data-access operations.
 * Acts as the immutable audit log of all voting activity.
 */
public interface VoteRepository {


    Vote save(Vote vote);


    boolean hasVoterVotedInElection(String voterId, String electionId);


    List<Vote> findByElectionId(String electionId);


    List<Vote> findByVoterId(String voterId);


    int count();
}
