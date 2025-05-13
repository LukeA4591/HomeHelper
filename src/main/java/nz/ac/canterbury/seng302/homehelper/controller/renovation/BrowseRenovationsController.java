package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * Controller responsible for handling browsing of renovation requests.
 */
@Controller
public class BrowseRenovationsController {
    private final RenovationService renovationService;

    @Autowired
    public BrowseRenovationsController(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    /**
     * Handles GET requests to browse public renovations.
     *
     * @param page               current page number
     * @param gotoPage           page to navigate to next
     * @param model              the model to populate attributes for the view.
     * @param redirectAttributes redirection attributes
     * @return the name of the browse renovation page template or a redirection link.
     */
    @GetMapping("/browse")
    public String getBrowseRenovations(@RequestParam(name = "page", defaultValue = "1") int page,
                                       @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                       Model model, RedirectAttributes redirectAttributes) {
        String redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                renovationService::getPublicRenovations, model,
                redirectAttributes, Map.of());

        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("activeLink", "Browse Renovations");
        return "pages/renovation/browseRenovationsPage";
    }
}
