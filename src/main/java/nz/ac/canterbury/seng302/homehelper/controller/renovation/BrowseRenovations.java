package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BrowseRenovations {

    @GetMapping("/browse")
    public String getBrowseRenovations() {
        return "pages/renovation/browseRenovationsPage";
    }
}
