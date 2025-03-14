package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

/**
 * Renovation repository accessor using Spring's @link{CrudRepository}.
 */
public interface RenovationRepository extends CrudRepository<Renovation, Long> {
    List<Renovation> findAll();

    /**
     * Finds a renovation by its exact name (case-insensitive).
     * @param name The name of the renovation.
     * @return An Optional containing the renovation if found, otherwise empty.
     */
    @Query("SELECT r FROM Renovation r WHERE LOWER(r.name) = LOWER(:name)")
    Optional<Renovation> findByName(String name);


    /**
     * Finds renovations whose names contain the given string (case-insensitive) .
     * @param name The partial name to search for.
     * @return A list of renovations that match the search criteria.
     */
    @Query("SELECT r FROM Renovation r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Renovation> findByNameContainingIgnoreCase(String name);

    @Query("SELECT r from Renovation  r WHERE r.id = :id")
    Optional<Renovation> findById(long id);
}
