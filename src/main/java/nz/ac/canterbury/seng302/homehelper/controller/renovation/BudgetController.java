package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.entity.ExpenseCategory;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.BudgetException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.model.BudgetDto;
import nz.ac.canterbury.seng302.homehelper.service.BudgetService;
import nz.ac.canterbury.seng302.homehelper.service.ExpenseService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.math.BigDecimal;
import java.util.Optional;

import static java.util.Arrays.stream;
import static nz.ac.canterbury.seng302.homehelper.validation.RenovationBudgetValidation.validateBudgetField;

@Controller
public class BudgetController {
    private final BudgetService budgetService;
    private final UserService userService;
    private final RenovationService renovationService;
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final ExpenseService expenseService;

    public BudgetController(BudgetService budgetService, RenovationService renovationService, UserService userService, RenovationService renovationService1, ExpenseService expenseService) {
        this.budgetService = budgetService;
        this.userService = userService;
        this.renovationService = renovationService1;
        this.expenseService = expenseService;
    }

    /**
     * Gets the budgeting page for a specific renovation
     *
     * @param id renovation id
     * @param model model to populate the view with the budget object
     * @return thymeleaf template for the budgeting page
     */
    @GetMapping("/myRenovations/{id}/budget")
    public String budgetPage(@PathVariable long id, Model model) throws NoResourceFoundException {
        Budget budget = budgetService.findByRenovationId(id).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        BigDecimal miscellaneousTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.MISCELLANEOUS);
        BigDecimal materialTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.MATERIAL);
        BigDecimal labourTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.LABOUR);
        BigDecimal equipmentTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.EQUIPMENT);
        BigDecimal professionalServiceTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.PROFESSIONAL_SERVICES);
        BigDecimal permitTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.PERMIT);
        BigDecimal cleanUpTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.CLEANUP);
        BigDecimal deliveryTotal = expenseService.totalExpenseByRenovationAndCategory(id, ExpenseCategory.DELIVERY);
        model.addAttribute("miscellaneousTotal", miscellaneousTotal);
        model.addAttribute("materialTotal", materialTotal);
        model.addAttribute("labourTotal", labourTotal);
        model.addAttribute("equipmentTotal", equipmentTotal);
        model.addAttribute("professionalServiceTotal", professionalServiceTotal);
        model.addAttribute("permitTotal", permitTotal);
        model.addAttribute("cleanUpTotal", cleanUpTotal);
        model.addAttribute("deliveryTotal", deliveryTotal);
        model.addAttribute("budget", budget);
        return "pages/budget/budgetingPage";
    }

    /**
     * Get the edit budget form
     * @param id the ID of the renovation
     * @param model the model to pass information to the html page
     * @return the edit budget page
     */
    @GetMapping("myRenovations/{id}/editBudget")
    public String editBudget(@PathVariable(name = "id") long id, Model model) throws NoResourceFoundException {
        model.addAttribute("id", id);
        Budget budget = budgetService.findByRenovationId(id).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        model.addAttribute("budget", budget);
        return "pages/renovation/editBudgetPage";
    }

    /**
     * Post for a budget, checks a budgetDTO is valid then updates a renovations budget
     * @param id renovations id
     * @param budgetDto data transfer object of budget information
     * @param model the model to pass information to the html page
     * @return the editBudgetPage on error, or redirect to myRenovations/{id} on success
     */
    @PostMapping("/myRenovations/{id}/editBudget")
    public String postEditBudget(@PathVariable(name = "id") long id,
                                 @ModelAttribute BudgetDto budgetDto, HttpServletRequest request,
                                 Model model){
        logger.info("POST /myRenovations/{id}/editBudget/");

        try {
            User user = UserUtil.getUserFromHttpServletRequest(userService, request);
            Renovation renovation = renovationService.getRenovation(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                            "Renovation with the provided ID was not found"));
            if(user != renovation.getOwner()){
                throw new UnauthenticatedException();
            }
            Budget budget = validateBudgetField(budgetDto);
            long budgetId = renovation.getBudget().getId();
            budgetService.updateBudget(budgetId, budget);
        } catch (BudgetException e) {
            model.addAttribute("miscellaneousError", e.getFieldErrors().get("Miscellaneous"));
            model.addAttribute("materialError", e.getFieldErrors().get("Material"));
            model.addAttribute("labourError", e.getFieldErrors().get("Labour"));
            model.addAttribute("equipmentError", e.getFieldErrors().get("Equipment"));
            model.addAttribute("professionalServiceError", e.getFieldErrors().get("Professional Service"));
            model.addAttribute("permitError", e.getFieldErrors().get("Permit"));
            model.addAttribute("cleanupError", e.getFieldErrors().get("Cleanup"));
            model.addAttribute("deliveryError", e.getFieldErrors().get("Delivery"));
            model.addAttribute("budget", budgetDto);
            model.addAttribute("id", id);
            return "pages/renovation/editBudgetPage";
        }

        return "redirect:/myRenovations/" + id;
    }

}
