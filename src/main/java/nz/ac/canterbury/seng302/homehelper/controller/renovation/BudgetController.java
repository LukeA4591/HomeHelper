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

    public BudgetController(BudgetService budgetService, RenovationService renovationService, UserService userService, RenovationService renovationService1) {
        this.budgetService = budgetService;
        this.userService = userService;
        this.renovationService = renovationService1;
    }

    /**
     * Gets the budgeting page for a specific renovation
     *
     * @param id renovation id
     * @param model model to populate the view with the budget object
     * @param request the request from the client to get the logged-in user
     * @return thymeleaf template for the budgeting page
     */
    @GetMapping("/myRenovations/{id}/budget")
    public String budgetPage(@PathVariable long id, HttpServletRequest request, Model model) throws NoResourceFoundException {
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        if(user != renovation.getOwner()){
            throw new UnauthenticatedException();
        }
        Budget budget = budgetService.findByRenovationId(id).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

        model.addAttribute("miscExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.MISCELLANEOUS));
        model.addAttribute("miscBudget", budget.getMiscellaneousBudget());

        model.addAttribute("materialExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.MATERIAL));
        model.addAttribute("materialBudget", budget.getMaterialBudget());

        model.addAttribute("labourExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.LABOUR));
        model.addAttribute("labourBudget", budget.getLabourBudget());

        model.addAttribute("equipmentExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.EQUIPMENT));
        model.addAttribute("equipmentBudget", budget.getEquipmentBudget());

        model.addAttribute("serviceExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.PROFESSIONAL_SERVICES));
        model.addAttribute("serviceBudget", budget.getProfessionalServiceBudget());

        model.addAttribute("permitExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.PERMIT));
        model.addAttribute("permitBudget", budget.getPermitBudget());

        model.addAttribute("cleanupExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.CLEANUP));
        model.addAttribute("cleanupBudget", budget.getCleanupBudget());

        model.addAttribute("deliveryExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.DELIVERY));
        model.addAttribute("deliveryBudget", budget.getDeliveryBudget());

        model.addAttribute("budgetSum", budget.getBudgetSum());
        model.addAttribute("expenseSum", renovationService.getExpenseTotal(renovationService.getExpenses(renovation)));
        model.addAttribute("renovation", renovation);
        return "pages/budget/budgetingPage";
    }

    /**
     * Get the edit budget form
     * @param id the ID of the renovation
     * @param model the model to pass information to the html page
     * @param request the request from the client to get the logged-in user
     * @return the edit budget page
     */
    @GetMapping("myRenovations/{id}/editBudget")
    public String editBudget(@PathVariable(name = "id") long id, HttpServletRequest request, Model model) throws NoResourceFoundException {
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        if(user != renovation.getOwner()){
            throw new UnauthenticatedException();
        }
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
     * @param request the request from the client to get the logged-in user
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
                    .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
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
        } catch (NoResourceFoundException e) {
            throw new RuntimeException(e);
        }

        return "redirect:/myRenovations/" + id + "/budget";
    }

}
