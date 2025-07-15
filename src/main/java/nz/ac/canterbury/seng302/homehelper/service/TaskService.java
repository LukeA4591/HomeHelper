package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


/**
 * Service class for Task, defined by the @link{Service} annotation.
 * This class links automatically with @link{TaskRepository} and @link{ExpenseRepository}, see
 * the @link{Autowired} annotation below
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ExpenseRepository expenseRepository;

    /**
     * Constructs a {@code RenovationService} with the given repositories.
     *
     * @param taskRepository          The repository for handling tasks.
     * @param expenseRepository       The repository for handling expenses.
     */
    @Autowired
    public TaskService(TaskRepository taskRepository, ExpenseRepository expenseRepository) {
        this.taskRepository = taskRepository;
        this.expenseRepository = expenseRepository;
    }

    /**
     * Returns expense by ID
     *
     * @param id ID of expense to be found
     * @return returns expense else returns Optional.empty()
     */
    public Optional<Expense> findExpenseById(long id) {
        return expenseRepository.findById(id);
    }

    /**
     * Returns a list of expenses of a task by searching its name
     *
     * @param name   the name of the searched expense/s
     * @param taskId the ID of the task the expense belongs to
     * @return a list of expenses that match the searched name for a task
     */
    public List<Expense> findExpenseByNameAndTask(String name, long taskId) {
        return expenseRepository.findByNameAndTask(name, taskId);
    }

    /**
     * Adds a new expense to the database.
     *
     * @param expenseId The expense to be added
     * @param taskId The task that the expense to be added belongs to
     */
    public void saveExpenseToTask(long expenseId, long taskId) {
        Task task = taskRepository.findTaskById(taskId).orElseThrow();
        Expense expense = expenseRepository.findById(expenseId).orElseThrow();

        task.addExpense(expense);
        expenseRepository.save(expense);
    }

    /**
     * Removes an existing expense from the database
     *
     * @param expenseId The expense to be removed
     * @param taskId The task that the expense to be removed belongs to
     */
    public void removeExpenseFromTask(long expenseId, long taskId) {
        Task task = taskRepository.findTaskById(taskId).orElseThrow();
        Expense expense = expenseRepository.findById(expenseId).orElseThrow();

        task.removeExpense(expense);
        expenseRepository.delete(expense);
    }

}
