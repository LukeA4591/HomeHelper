package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class VerificationController {

    Logger logger = LoggerFactory.getLogger(VerificationController.class);

    private final UserService userService;

    @Autowired
    public VerificationController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GETs verification code input page
     * @return verification page
     */
    @GetMapping("/verificationPage")
    public String verificationPage() {
        logger.info("GET /verification");
        return "verificationPage";
    }

}
