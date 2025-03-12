package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.User;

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

import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Controller
public class LoginController {

//    DataManager dataManager = new DataManager();
//
//    Logger logger = LoggerFactory.getLogger(LoginController.class);
//
//    public LoginController() throws SQLException {
//    }
//
//    /**
//     * GETs initial login page
//     * @return  Login page
//     */
//    @GetMapping("/login")
//    public String loginPage(Model model) {
//        logger.info("GET /login");
//        model.addAttribute("user", new User());
//        return "login";
//    }
//
//    /**
//     * Duplicate from RegisterController
//     * Validate email format (must be of form "name@domain.tld"); must not be an empty string
//     * @param email     Email string to validate
//     * @return          Boolean result of evaluation
//     */
//    public boolean validateEmail(String email) {
//        // Regex modified from one found at https://stackoverflow.com/questions/8204680/java-regex-email/8204716#8204716
//        Pattern regex = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{1,}$", Pattern.CASE_INSENSITIVE);
//        Matcher matcher = regex.matcher(email);
//        return matcher.matches();
//    }
//
//    @Autowired
//    private AuthenticationManager authManager;
//
//    /**
//     * Log in and authenticate the user OR reject login if credentials are invalid
//     * @param user           User object
//     * @param model          Model
//     * @param request        HTTP request object
//     * @return               Either remain on login page or redirect to main page
//     * @throws SQLException
//     */
//    @PostMapping("/do_login")
//    public String submitLogin(@ModelAttribute User user, Model model, HttpServletRequest request) throws SQLException {
//        //logger.info("POST /do_login - Email: {}, Password: {}", user.getEmail(), user.getPassword());
//
//        String email = user.getEmail();
//        String password = user.getPassword();
//
//        if (!validateEmail(email)) {
//            //Check email format is valid
//            model.addAttribute("loginMessage", "Email address must be of the form 'jane@doe.nz'.");
//        } else if (!dataManager.signIn(email, password)) {
//            // Check if password is incorrect
//            model.addAttribute("loginMessage", "The email address is unknown, or the password is invalid.");
//        } else {
//            // Authenticate user
//            Authentication authRequest = UsernamePasswordAuthenticationToken.unauthenticated(email, password);
//            Authentication authResponse = authManager.authenticate(authRequest);
//
//            if (authResponse.isAuthenticated())
//            {
//                model.addAttribute("loginMessage", "Login successful!");
//
//                // Reference: https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html
//                // https://www.baeldung.com/manually-set-user-authentication-spring-security
//                // I have no idea how this works honestly
//                SecurityContext securityContext = SecurityContextHolder.getContext();
//                securityContext.setAuthentication(authResponse);
//                SecurityContextHolderStrategy strategy = SecurityContextHolder.getContextHolderStrategy();
//                strategy.setContext(securityContext);
//                HttpSession session = request.getSession(true);
//                session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
//
//                logger.info(authResponse.getPrincipal().toString());
//                // User logged in
//                return "redirect:/mainPage";
//            }
//        }
//        // Login rejected
//        return "login";
//    }

}
