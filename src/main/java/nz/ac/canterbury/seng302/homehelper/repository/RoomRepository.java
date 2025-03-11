package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

/**
 * Room repository accessor using Spring's @link{CrudRepository}.
 */
public interface RoomRepository extends CrudRepository<Room, Long> {

    /**
     * Finds a room by its exact name (case-insensitive).
     * @param name The name of the renovation.
     * @return An Optional containing the renovation if found, otherwise empty.
     */
    @Query("SELECT r FROM Room r WHERE LOWER(r.name) = LOWER(:name)")
    Optional<Room> findByName(String name);

    @Query("Select r FROM Room r WHERE LOWER(r.name) = Lower(:name) AND r.renovation.id = :renovationId")
    Optional<Room> findByNameAndRenovation(String name, Long renovationId);


}
