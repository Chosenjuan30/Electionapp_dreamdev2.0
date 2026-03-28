package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Voter;

import java.util.List;
import java.util.Optional;

/**
 * Contract for all Voter data-access operations.
 * Implementations may use any backing store (in-memory, file, database).
 */
public interface VoterRepository {


    Voter save(Voter voter);


    Optional<Voter> findById(String id);


    Optional<Voter> findByEmail(String email);


    boolean existsByEmail(String email);


    List<Voter> findAll();


    int count();
}
