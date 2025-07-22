package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class InvitationController {
    private final Logger logger = LoggerFactory.getLogger(InvitationController.class);


    @PostMapping("/myRenovations/{id}/invite")
    public String inviteMembersToRenovation(@PathVariable String id, @RequestParam(name = "invitees[]", required = false) List<String> invitees) {

        logger.info("Invitees {}", invitees);
        if (invitees == null) {
            logger.info("Invitees is null");
        } else {
            logger.info("{}", invitees.size());
        }
        return "redirect:/myRenovations/" + id;
    }
}
