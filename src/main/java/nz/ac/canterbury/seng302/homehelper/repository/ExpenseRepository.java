package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

/**
 * Expense repository accessor using Spring's @link{CrudRepository}.
 */
public interface ExpenseRepository extends CrudRepository<Expense, Long> {

    /**
     * Gets all expenses
     *
     * @return a list of all expenses
     */
    List<Expense> findAll();

    /**
     * Finds an expense by its id
     *
     * @param id the id of the expense
     * @return An optional containing the expense if found, otherwise empty.
     */
    @Query("SELECT e from Expense e WHERE e.id = :id")
    Optional<Expense> findById(long id);

    /**
     * Finds an expense by its exact name (case-insensitive) and its task id.
     *
     * @param name   The name of the expense.
     * @param taskId The id of the task.
     * @return A list containing the expense/s, returns an empty list if none found
     */
    @Query("Select e FROM Expense e WHERE LOWER(e.expenseName) = Lower(:name) AND e.task.id = :taskId")
    List<Expense> findByNameAndTask(String name, long taskId);
}
