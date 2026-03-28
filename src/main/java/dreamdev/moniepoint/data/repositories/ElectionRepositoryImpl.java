package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Election;
import dreamdev.moniepoint.data.models.ElectionStatus;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link ElectionRepository}.
 */
public class ElectionRepositoryImpl implements ElectionRepository {

    private final Map<String, Election> store = new HashMap<>();

    @Override
    public Election save(Election election) {
        store.put(election.getId(), election);
        return election;
    }

    @Override
    public Optional<Election> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Election> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public List<Election> findByStatus(ElectionStatus status) {
        return store.values()
                .stream()
                .filter(election -> election.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return store.size();
    }
}
