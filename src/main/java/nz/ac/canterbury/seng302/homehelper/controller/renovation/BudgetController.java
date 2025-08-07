package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import ch.qos.logback.core.model.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class BudgetController {
    /**
     * Gets the budgeting page for a specific renovation
     *
     * @param id renovation id
     * @param model model to populate the view with the budget object
     * @return thymeleaf template for the budgeting page
     */
    @GetMapping("/myRenovations/{id}/budget")
    public String budgetPage(@PathVariable String id, Model model) {
        return "pages/budget/budgetingPage";
    }
}
