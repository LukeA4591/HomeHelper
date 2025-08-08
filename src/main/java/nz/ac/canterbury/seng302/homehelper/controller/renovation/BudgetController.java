package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.service.BudgetService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService, RenovationService renovationService) {
        this.budgetService = budgetService;
    }

    /**
     * Gets the budgeting page for a specific renovation
     *
     * @param id renovation id
     * @param model model to populate the view with the budget object
     * @return thymeleaf template for the budgeting page
     */
    @GetMapping("/myRenovations/{id}/budget")
    public String budgetPage(@PathVariable long id, Model model) {
        Optional<Budget> budget = budgetService.findByRenovationId(id);
        budget.ifPresent(value -> model.addAttribute("budget", value));
        if (budget.isEmpty()) {
            model.addAttribute("budget", new Budget(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
            // Probably unnecessary; all Renovations should have a budget on creation
        }
        return "pages/budget/budgetingPage";
    }

    /**
     * Get the edit budget form
     * @param id the ID of the renovation
     * @param model the model to pass information to the html page
     * @return the edit budget page
     */
    @GetMapping("myRenovations/{id}/editBudget")
    public String editBudget(
            @PathVariable(name = "id") long id, Model model) {
        model.addAttribute("id", id);
        Optional<Budget> budget = budgetService.findByRenovationId(id);
        budget.ifPresent(value -> model.addAttribute("budget", value));
        if (budget.isEmpty()) {
            model.addAttribute("budget", new Budget(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
            // Probably unnecessary; as above
        }
        return "pages/renovation/editBudgetPage";
    }

}
