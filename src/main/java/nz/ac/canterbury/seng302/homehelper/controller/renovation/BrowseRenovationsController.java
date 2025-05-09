package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class BrowseRenovationsController {
    private final RenovationService renovationService;

    @Autowired
    public BrowseRenovationsController(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    @GetMapping("/browse")
    public String getBrowseRenovations(Model model) {
        List<Renovation> renovations = renovationService.getPublicRenovations();
        model.addAttribute("renovations", renovations);
        model.addAttribute("activeLink", "Browse Renovations");
        return "pages/renovation/browseRenovationsPage";
    }
}
