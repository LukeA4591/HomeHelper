package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.repository.BudgetRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service class for Budget, defined by the @link{Service} annotation.
 * This class links automatically with @link{BudgetRepository}, see
 * the @link{Autowired} annotation below
 */
@Service
public class BudgetService {
    private final BudgetRepository budgetRepository;

    /**
     * Constructs a {@code BudgetService} with the given repositories.
     *
     * @param budgetRepository     The repository for handling budgets
     */
    @Autowired
    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    /**
     * Retrieves a budget by its unique identifier.
     *
     * @param id The unique ID of the budget.
     * @return An optional containing the budget if found, otherwise empty.
     */
    public Optional<Budget> findById(long id) {
        return budgetRepository.findById(id);
    }

    /**
     * Finds a budget by its renovation's id
     *
     * @param renovationId the id of the renovation mapped to the budget
     * @return An optional containing the budget if found, otherwise empty.
     */
    public Optional<Budget> findByRenovationId(long renovationId) {
        return budgetRepository.findByRenovationId(renovationId);
    }

    /**
     * Creates and saves a new budget.
     */
    public Budget createBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    //TODO: make method/s for updating budget

}
