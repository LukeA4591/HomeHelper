package nz.ac.canterbury.seng302.homehelper.utility;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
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
     * @throws UnauthenticatedException if the user is unauthenticated.
     */
    public static User getUserFromHttpServletRequest(UserService userService, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            return userService.findUserById(id);
        }
        throw new UnauthenticatedException();
    }

    /**
     * Reformats date to a more readable form
     *
     * @param date Date string in form YYYY-MM-DD
     * @return Date string in form DD/MM/YYYY
     */
    public static String formatDate(String date) {
        String[] dateArray = date.split("-");
        return dateArray[2] + "/" + dateArray[1] + "/" + dateArray[0];
    }


}
