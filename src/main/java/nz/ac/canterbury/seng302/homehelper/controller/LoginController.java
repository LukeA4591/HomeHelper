package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.ServletException;
import nz.ac.canterbury.seng302.homehelper.entity.User;

import nz.ac.canterbury.seng302.homehelper.exceptions.UserValidationException;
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

        // redirect the user to home if they are already logged in
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/";
        }

        model.addAttribute("user", new User());
        model.addAttribute("activeLink", "login");
        return "login";
    }

    @GetMapping("/logout")
    public String logoutPage(HttpServletRequest request) {
        try {
            request.logout();
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
        return "redirect:/login";
    }

    /**
     * Log in and authenticate the user OR reject login if credentials are invalid
     * @param user           User object
     * @param model          Model
     * @param request        HTTP request object
     * @return               Either remain on login page or redirect to main page
     */
    @PostMapping("/do_login")
    public String submitLogin(@ModelAttribute User user, Model model, HttpServletRequest request) throws SQLException, InvalidKeySpecException, NoSuchAlgorithmException {
        logger.info("POST /do_login - Email: {}, Password: {}", user.getEmail(), user.getPassword());

        try {
            userService.validateUserForSignIn(user);
            request.login(user.getEmail(), user.getPassword());
        } catch (Exception e) {
            model.addAttribute("loginMessage", e.getMessage());
            return "login";
        } catch (ServletException e) {
            throw new RuntimeException(e);
        } catch (UserValidationException e) {
            HttpSession session = request.getSession(true);
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userMessage", e.getMessage());
            return "redirect:/verificationPage";
        }
        return "redirect:/userPage";
    }

}
