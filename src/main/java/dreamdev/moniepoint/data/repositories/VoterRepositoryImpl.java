package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Voter;

import java.util.*;

/**
 * In-memory implementation of {@link VoterRepository}.
 * Uses a {@link HashMap} keyed by voter ID for O(1) lookups.
 */
public class VoterRepositoryImpl implements VoterRepository {

    private final Map<String, Voter> store = new HashMap<>();

    @Override
    public Voter save(Voter voter) {
        store.put(voter.getId(), voter);
        return voter;
    }

    @Override
    public Optional<Voter> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Voter> findByEmail(String email) {
        return store.values()
                .stream()
                .filter(voter -> voter.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public boolean existsByEmail(String email) {
        return store.values()
                .stream()
                .anyMatch(voter -> voter.getEmail().equalsIgnoreCase(email));
    }

    @Override
    public List<Voter> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public int count() {
        return store.size();
    }
}
