package nz.ac.canterbury.seng302.homehelper.utility;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;

import java.security.Principal;

/**
 * Utility class for user-related operations.
 */
public class UserUtil {

    /**
     * Retrieves the {@link User} object associated with the current HTTP request.
     *
     * @param userService The {@link UserService} used to fetch user details.
     * @param request     The {@link HttpServletRequest} containing the user principal.
     * @return The {@link User} object corresponding to the authenticated user.
     * @throws RuntimeException if the user is unauthenticated.
     */
    public static User getUserFromHttpServletRequest(UserService userService, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            return userService.findUserById(id);
        }
        throw new RuntimeException("Unauthenticated");
    }
}
