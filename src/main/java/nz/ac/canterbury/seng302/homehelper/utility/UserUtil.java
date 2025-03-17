package nz.ac.canterbury.seng302.homehelper.utility;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;

import java.security.Principal;

public class UserUtil {
    public static User getUserFromHttpServletRequest(UserService userService, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            return userService.findUserById(id);
        }
        throw new RuntimeException("Unauthenticated");
    }
}
