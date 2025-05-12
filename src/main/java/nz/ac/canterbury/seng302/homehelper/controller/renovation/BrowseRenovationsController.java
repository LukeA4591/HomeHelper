package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.apache.coyote.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class BrowseRenovationsController {
    private final RenovationService renovationService;

    @Autowired
    public BrowseRenovationsController(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    @GetMapping("/browse")
    public String getBrowseRenovations(Model model,
                                       @RequestParam(name = "page", defaultValue = "1") int page,
                                       @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                       RedirectAttributes redirectAttributes) {
        String redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                (pageable) -> renovationService.getPublicRenovations(pageable), model,
                redirectAttributes, Map.of());

        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("activeLink", "Browse Renovations");
        return "pages/renovation/browseRenovationsPage";
    }
}
