package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * Task repository accessor using Spring's @link{CrudRepository}.
 */
public interface TaskRepository extends PagingAndSortingRepository<Task, Integer>{

    /**
     * Finds a task by its exact name (case-insensitive) and its renovation id.
     * @param name The name of the task.
     * @param renovationId The id of the renovation.
     * @return An optional containing the task if found, otherwise empty.
     */
    @Query("Select t FROM Task t WHERE LOWER(t.name) = Lower(:name) AND t.renovation.id = :renovationId")
    Optional<Task> findByNameAndRenovation(String name, Long renovationId);

    /**
     * TODO
     * @param renovationId
     * @param pageable
     * @return
     */
    Page<Task> findByRenovationId(Long renovationId, Pageable pageable);

    /**
     * Finds a task by its id
     * @param id the id of the task
     * @return An optional containing the task if found, otherwise empty.
     */
    @Query("SELECT t from Task  t WHERE t.id = :id")
    Optional<Task> findTaskById(long id);
}
