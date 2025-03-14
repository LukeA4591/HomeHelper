package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Controller
public class LoginController {

    Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final UserService userService;

    @Autowired
    public LoginController(UserService userService)  {
        this.userService = userService;
    }

    /**
     * GETs initial login page
     * @return  Login page
     */
    @GetMapping("/login")
    public String loginPage(Model model) {
        logger.info("GET /login");
        model.addAttribute("user", new User());
        model.addAttribute("activeLink", "login");
        return "login";
    }

    /**
     * Duplicate from RegisterController
     * Validate email format (must be of form "name@domain.tld"); must not be an empty string
     * @param email     Email string to validate
     * @return          Boolean result of evaluation
     */
    public boolean validateEmail(String email) {
        // Regex modified from one found at https://stackoverflow.com/questions/8204680/java-regex-email/8204716#8204716
        Pattern regex = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{1,}$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = regex.matcher(email);
        return matcher.matches();
    }

    @Autowired
    private AuthenticationManager authManager;

    /**
     * Log in and authenticate the user OR reject login if credentials are invalid
     * @param user           User object
     * @param model          Model
     * @param request        HTTP request object
     * @return               Either remain on login page or redirect to main page
     * @throws SQLException
     */
    @PostMapping("/do_login")
    public String submitLogin(@ModelAttribute User user, Model model, HttpServletRequest request) throws SQLException, InvalidKeySpecException, NoSuchAlgorithmException {
        logger.info("POST /do_login - Email: {}, Password: {}", user.getEmail(), user.getPassword());
        try {
            userService.validateUserForSignIn(user);
            Authentication authRequest = UsernamePasswordAuthenticationToken.unauthenticated(user.getEmail(), user.getPassword());
            Authentication authResponse = authManager.authenticate(authRequest);

            if (authResponse.isAuthenticated()) {

                // Reference: https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html
                // https://www.baeldung.com/manually-set-user-authentication-spring-security
                // I have no idea how this works honestly
                SecurityContext securityContext = SecurityContextHolder.getContext();
                securityContext.setAuthentication(authResponse);
                SecurityContextHolderStrategy strategy = SecurityContextHolder.getContextHolderStrategy();
                strategy.setContext(securityContext);
                HttpSession session = request.getSession(true);
                session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);

                logger.info(authResponse.getPrincipal().toString());
                // User logged in
                return "redirect:/home"; //TODO change to correct url
            } else {
                //Probably not the best thing to do because it doesn't tell user what is wrong
                return "redirect:/login";
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("registerError", e.getMessage());
            return "login";

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

}
