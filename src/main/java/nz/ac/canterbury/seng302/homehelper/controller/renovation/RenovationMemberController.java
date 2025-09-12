package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationMemberService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Optional;

@Controller
public class RenovationMemberController {
    private final RenovationMemberService renovationMemberService;
    private final UserService userService;

    public RenovationMemberController(RenovationMemberService renovationMemberService, RenovationService renovationService, UserService userService) {
        this.renovationMemberService = renovationMemberService;
        this.userService = userService;
    }

    @PostMapping("/renovation/{renovationId}/removeMember")
    public String removeRenovationMember(@PathVariable String renovationId,
                                         @RequestParam(name = "renovationMember") RenovationMember renovationMember,
                                         HttpServletRequest request) throws Exception {
        Optional<User> optionalUser = UserUtil.getOptionalUserFromHttpServletRequest(userService, request);
        if (optionalUser.isEmpty()) {
            return "pages/notFoundPage";
        } else {
            User user = UserUtil.getUserFromHttpServletRequest(userService, request);
            Renovation renovation = renovationMember.getRenovation();
            if(!user.getEmail().equals(renovation.getOwner().getEmail())) {
                return  "pages/notFoundPage";
            }
        }
        renovationMemberService.checkMembership(renovationMember.getUser(),renovationMember.getRenovation());
        renovationMemberService.deleteRenovationMember(renovationMember);
       return "redirect:/renovation/" + renovationId + "/members";
    }
}
