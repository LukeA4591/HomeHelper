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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Service class for User, defined by the @link{Service} annotation.
 * This class links automatically with @link{UserRepository}, see @link{Autowired}
 * constructor below
 */
@Service
public class UserService {

    Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    private final PasswordUtil passwordUtil;

    private UserUtil userUtil;

    /**
     * Constructs a {@code UserService} with the user repository
     * @param userRepository the repository for handling users
     */
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userUtil = new UserUtil();
        this.passwordUtil = new PasswordUtil();
    }

    /**
     * Adds a user to the database if the user details are valid and throws an exception if they're not
     * @param user to be added to the database
     * @return the user that is added to the database
     * @throws IllegalArgumentException thrown if user details are incorrect
     * @throws InvalidKeySpecException thrown due to a hashing issue
     * @throws NoSuchAlgorithmException thrown due to a hashing issue
     */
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

        user.setDate(LocalDateTime.now());
        return userRepository.save(user);
    }

    /**
     * Validates that the user is able to be logged in
     * @param user to log in
     * @throws IllegalArgumentException thrown if email is unknown, in the wrong format or password is incorrect
     * @throws InvalidKeySpecException thrown due to a hashing issue
     * @throws NoSuchAlgorithmException thrown due to a hashing issue
     */
    public void validateUserForSignIn(User user) throws IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException {
        String emailCheck = userUtil.validateEmail(user.getEmail());
        if (!emailCheck.equals("Success")) {
            throw new IllegalArgumentException(emailCheck);
        }

        if (!checkUserExists(user.getEmail())) {
            throw new IllegalArgumentException("The email address is unknown, or the password is invalid.");
        }

        User userFromDB = userRepository.findByEmail(user.getEmail()).get(0);
        String hash = userFromDB.getPassword();
        byte[] salt = passwordUtil.getSalt(hash);
        String newHash = passwordUtil.hashPasswordWithSalt(user.getPassword(), salt);
        if (!Objects.equals(hash, newHash)) {
            throw new IllegalArgumentException("The email address is unknown, or the password is invalid.");
        }
    }

    /**
     * Checks that a user with a given email is part of the database
     * @param email email of user
     * @return bool stating if a user has been found or not
     */
    public Boolean checkUserExists(String email) {
        List<User> users =  userRepository.findByEmail(email);
        return !users.isEmpty();
    }

    /**
     * Finds the user by email
     * @param email email of the user
     * @return the user that has been found in the database
     */
    public User findUserByEmail(String email) {
        List<User> users =  userRepository.findByEmail(email);
        return users.isEmpty() ? null : users.get(0);
    }


}
