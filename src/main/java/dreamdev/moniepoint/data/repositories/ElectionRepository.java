package dreamdev.moniepoint.data.repositories;

import dreamdev.moniepoint.data.models.Election;
import dreamdev.moniepoint.data.models.ElectionStatus;

import java.util.List;
import java.util.Optional;

/**
 * Contract for all Election data-access operations.
 */
public interface ElectionRepository {

    Election save(Election election);


    Optional<Election> findById(String id);


    List<Election> findAll();


    List<Election> findByStatus(ElectionStatus status);


    int count();
}
