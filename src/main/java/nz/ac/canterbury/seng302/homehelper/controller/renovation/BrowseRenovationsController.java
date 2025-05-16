package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * Controller responsible for handling browsing of renovation requests.
 */
@Controller
public class BrowseRenovationsController {
    private final RenovationService renovationService;

    private final TagService tagService;

    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    @Autowired
    public BrowseRenovationsController(RenovationService renovationService, TagService tagService) {
        this.renovationService = renovationService;
        this.tagService = tagService;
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
                                       @RequestParam(name = "search", required = false, defaultValue = "") String search,
                                       @RequestParam(name = "selectedTagList", required = false) List<String> selectedTagList,
                                       Model model, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        logger.info(search);
        logger.info(String.valueOf(selectedTagList));
        Principal userPrincipal = request.getUserPrincipal();
        String redirect = null;
        if (userPrincipal == null) {
            if (search.isEmpty() && (selectedTagList == null || selectedTagList.isEmpty())) {
                redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                        renovationService::getPublicRenovations, model,
                        redirectAttributes, Map.of());
            } else if (selectedTagList == null || selectedTagList.isEmpty()) {
                String normalizedSearch = search.trim().toLowerCase();
                redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                        pageable -> renovationService.getPublicRenovationsBySearch(normalizedSearch, pageable), model,
                        redirectAttributes, Map.of("search", normalizedSearch));
            } else {
                String normalizedSearch = search.trim().toLowerCase();
                redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                        pageable -> tagService.getPublicRenovationsByTags(selectedTagList, selectedTagList.size(), normalizedSearch, pageable), model,
                        redirectAttributes, Map.of("search", normalizedSearch));
            }
        } else {
            if (search.isEmpty() && (selectedTagList == null || selectedTagList.isEmpty())) {
                redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                        renovationService::getPublicRenovations, model,
                        redirectAttributes, Map.of());
            } else if (selectedTagList == null || selectedTagList.isEmpty()) {
                redirect=  "redirect:/myRenovations?search=" + search;
            } else {
                String normalizedSearch = search.trim().toLowerCase();
                redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                        pageable -> tagService.getPublicRenovationsByTags(selectedTagList, selectedTagList.size(), normalizedSearch, pageable), model,
                        redirectAttributes, Map.of("search", normalizedSearch));
            }
        }
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("activeLink", "Browse Renovations");
        return "pages/renovation/browseRenovationsPage";
    }
}
