package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.util.List;

@Service
public class UserService {

    Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    private final PasswordUtil passwordUtil;

    private UserUtil userUtil;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userUtil = new UserUtil();
        this.passwordUtil = new PasswordUtil();
    }

    public User addUser(User user) throws IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException {
        String fNameCheck = userUtil.validateName(user.getFname(), "First");
        String lNameCheck = userUtil.validateName(user.getLname(), "Last");
        String emailCheck = userUtil.validateEmail(user.getEmail());
        if (!fNameCheck.equals("Success")) {
            throw new IllegalArgumentException(fNameCheck);
        }
        if (!lNameCheck.equals("Success")) {
            throw new IllegalArgumentException(lNameCheck);
        }
        if (!emailCheck.equals("Success")) {
           throw new IllegalArgumentException(emailCheck);
        }
        if (checkUserExists(user.getEmail())) {
            throw new IllegalArgumentException("This email address is already in use.");
        }
        if (!userUtil.validatePasswordStrength(user.getPassword())) {
            throw new IllegalArgumentException("Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }
        if (!userUtil.validatePasswordMatch(user.getPassword(), user.getRetypePassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        String plaintextPassword = user.getPassword();
        String password = passwordUtil.hashPasswordWithSalt(plaintextPassword, passwordUtil.createSalt());
        user.setPassword(password);
        user.setRetypePassword(password);
        user.grantAuthority("ROLE_USER");
        try {
            userUtil.authenticateUser(user, plaintextPassword);
            // The HttpServlet idea was GPT'd
            // Ensures the authentication persists throughout the session
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
        } catch (Exception e) {
            logger.error("Error during auto-login: {}", e.getMessage(), e);
        }
        plaintextPassword = null;
        return userRepository.save(user);
    }

    public Boolean checkUserExists(String email) throws IllegalArgumentException {
        List<User> users =  userRepository.findByEmail(email);
        return !users.isEmpty();
    }

    public User findUserByEmail(String email) {
        List<User> users =  userRepository.findByEmail(email);
        return users.isEmpty() ? null : users.get(0);
    }
}
