package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.entity.ExpenseCategory;
import nz.ac.canterbury.seng302.homehelper.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
     * Saves a new budget.
     */
    public Budget saveBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    /**
     * Updates a specific budget category for a given budget.
     *
     * @param budgetId        The ID of the budget to update.
     * @param category        The category to update (from ExpenseCategory).
     * @param newAmount       The new amount to set.
     * @return An optional containing the updated budget if found, otherwise empty.
     */
    public Optional<Budget> updateBudgetCategory(long budgetId, ExpenseCategory category, BigDecimal newAmount) {
        Optional<Budget> budgetOptional = budgetRepository.findById(budgetId);

        if (budgetOptional.isPresent()) {
            Budget budget = budgetOptional.get();

            switch (category) {
                case MISCELLANEOUS:
                    budget.setMiscellaneousBudget(newAmount);
                    break;
                case MATERIAL:
                    budget.setMaterialBudget(newAmount);
                    break;
                case LABOUR:
                    budget.setLabourBudget(newAmount);
                    break;
                case EQUIPMENT:
                    budget.setEquipmentBudget(newAmount);
                    break;
                case PROFESSIONAL_SERVICES:
                    budget.setProfessionalServiceBudget(newAmount);
                    break;
                case PERMIT:
                    budget.setPermitBudget(newAmount);
                    break;
                case CLEANUP:
                    budget.setCleanupBudget(newAmount);
                    break;
                case DELIVERY:
                    budget.setDeliveryBudget(newAmount);
                    break;
            }

            Budget updatedBudget = budgetRepository.save(budget);
            return Optional.of(updatedBudget);
        } else {
            return Optional.empty();
        }
    }

}
