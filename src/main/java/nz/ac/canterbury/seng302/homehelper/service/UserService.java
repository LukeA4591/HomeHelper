package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserValidationException;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDateTime;
import java.util.List;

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

    private UserValidation userValidation;

    /**
     * Constructs a {@code UserService} with the user repository
     * @param userRepository the repository for handling users
     */
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userValidation = new UserValidation();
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
        String fNameCheck = userValidation.validateName(user.getFname(), "First");
        String lNameCheck = userValidation.validateName(user.getLname(), "Last");
        String emailFormatCheck = userValidation.validateEmailFormat(user.getEmail());
        String emailExistenceCheck = userValidation.checkRegisterEmail(userRepository, user.getEmail());
        String passwordStrengthCheck = userValidation.validatePasswordStrength(user.getPassword());
        String passwordMatchCheck = userValidation.validatePasswordMatch(user.getPassword(), user.getRetypePassword());
        if (!fNameCheck.isEmpty()) {
            throw new IllegalArgumentException(fNameCheck);
        }
        if (!lNameCheck.isEmpty()) {
            throw new IllegalArgumentException(lNameCheck);
        }
        if (!emailFormatCheck.isEmpty()) {
           throw new IllegalArgumentException(emailFormatCheck);
        }
        if (!emailExistenceCheck.isEmpty()) {
            throw new IllegalArgumentException(emailExistenceCheck);
        }
        if (!passwordStrengthCheck.isEmpty()) {
            throw new IllegalArgumentException(passwordStrengthCheck);
        }
        if (!passwordMatchCheck.isEmpty()) {
            throw new IllegalArgumentException(passwordMatchCheck);
        }
        String plaintextPassword = user.getPassword();
        String password = passwordUtil.hashPasswordWithSalt(plaintextPassword, passwordUtil.createSalt());
        user.setPassword(password);
        user.setRetypePassword(password);
        user.grantAuthority("ROLE_USER");
        plaintextPassword = null;
        user.setCreatedTimestamp(LocalDateTime.now());
        return userRepository.save(user);
    }

    /**
     * Validates that the user is able to be logged in
     * @param user to log in
     * @throws IllegalArgumentException thrown if email is unknown, in the wrong format or password is incorrect
     * @throws InvalidKeySpecException thrown due to a hashing issue
     * @throws NoSuchAlgorithmException thrown due to a hashing issue
     */
    public void validateUserForSignIn(User user) throws IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException, UserValidationException {
        String emailFormatCheck = userValidation.validateEmailFormat(user.getEmail());
        String emailExistenceCheck = userValidation.checkLoginEmail(userRepository, user.getEmail());
        if (!emailFormatCheck.isEmpty()) {
            throw new IllegalArgumentException(emailFormatCheck);
        }
        if (!emailExistenceCheck.isEmpty()) {
            throw new IllegalArgumentException(emailExistenceCheck);
        }
        User userFromDB = userRepository.findByEmail(user.getEmail()).get(0);
        String passwordCorrectCheck = userValidation.validatePasswordCorrect(userFromDB, user.getPassword(), passwordUtil);
        if (!passwordCorrectCheck.isEmpty()) {
            throw new IllegalArgumentException(passwordCorrectCheck);
        }

        String userActivatedCheck = userValidation.validateUserActivated(userFromDB);

        if (!userActivatedCheck.isEmpty()) {
            throw new UserValidationException(userActivatedCheck);
        }
    }

    /**
     * Updates user information including first name, last name and email. Throws illegal argument exception if updates are invalid
     * @param user user to update
     * @param updatedFirstName the updated first name
     * @param updatedLastName the updated last name
     * @param updatedEmail the updated email address
     * @throws IllegalArgumentException thrown if any of the inputs are invalid
     */
    public void updateUser(User user, String updatedFirstName, String updatedLastName, String updatedEmail) throws IllegalArgumentException {
        if (!user.getFname().equals(updatedFirstName)) {
            String fNameCheck = userValidation.validateName(updatedFirstName, "First");
            if (!fNameCheck.isEmpty()) {
                throw new IllegalArgumentException(fNameCheck);
            }
        }
        if (!user.getLname().equals(updatedLastName)) {
            String lNameCheck = userValidation.validateName(updatedLastName, "Last");
            if (!lNameCheck.isEmpty()) {
                throw new IllegalArgumentException(lNameCheck);
            }
        }
        if (!user.getEmail().equals(updatedEmail)) {
            String emailFormatCheck = userValidation.validateEmailFormat(updatedEmail);
            String emailExistenceCheck = userValidation.checkRegisterEmail(userRepository, updatedEmail);
            if (!emailFormatCheck.isEmpty()) {
                throw new IllegalArgumentException(emailFormatCheck);
            }
            if (!emailExistenceCheck.isEmpty()) {
                throw new IllegalArgumentException(emailExistenceCheck);
            }
        }
        // only apply changes once all validation has passed, else the object provided by user advice will be modified
        // until reloaded when urls change
        user.setFname(updatedFirstName);
        user.setLname(updatedLastName);
        user.setEmail(updatedEmail);
        userRepository.save(user);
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

    public User findUserById(long id) {
        List<User> users =  userRepository.findById(id);
        return users.isEmpty() ? null : users.get(0);
    }

    /**
     * Saves changes made to a user
     * @param user the user which is being saved
     */
    public void saveUser(User user) {
        userRepository.save(user);
    }

    /**
     * Deletes a user from the repository
     * @param user the user being deleted from the repository
     */
    public void deleteUser(User user) {
        userRepository.delete(user);
    }

}
