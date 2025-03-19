package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.UserPasswordUpdate;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDateTime;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException.*;

/**
 * Service class for User, defined by the @link{Service} annotation.
 * This class links automatically with @link{UserRepository}, see @link{Autowired}
 * constructor below
 */
@Service
public class UserService {

    Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    /**
     * Constructs a {@code UserService} with the user repository
     * @param userRepository the repository for handling users
     */
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
        String fNameCheck = UserValidation.validateName(user.getFname(), "First");
        String lNameCheck = UserValidation.validateName(user.getLname(), "Last");
        String emailFormatCheck = UserValidation.validateEmailFormat(user.getEmail());
        String emailExistenceCheck = UserValidation.checkRegisterEmail(userRepository, user.getEmail());
        String passwordStrengthCheck = UserValidation.validatePasswordStrength(user.getPassword());
        String passwordMatchCheck = UserValidation.validatePasswordMatch(user.getPassword(), user.getRetypePassword());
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
        String password = PasswordUtil.hashPasswordWithSalt(plaintextPassword, PasswordUtil.createSalt());
        user.setPassword(password);
        user.setRetypePassword(password);
        user.grantAuthority("ROLE_USER");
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
    public void validateUserForSignIn(User user) throws IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException {
        String emailFormatCheck = UserValidation.validateEmailFormat(user.getEmail());
        String emailExistenceCheck = UserValidation.checkLoginEmail(userRepository, user.getEmail());
        if (!emailFormatCheck.isEmpty()) {
            throw new IllegalArgumentException(emailFormatCheck);
        }
        if (!emailExistenceCheck.isEmpty()) {
            throw new IllegalArgumentException(emailExistenceCheck);
        }
        User userFromDB = userRepository.findByEmail(user.getEmail()).get(0);
        String passwordCorrectCheck = UserValidation.validatePasswordCorrect(userFromDB, user.getPassword());
        if (!passwordCorrectCheck.isEmpty()) {
            throw new IllegalArgumentException(passwordCorrectCheck);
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
            String fNameCheck = UserValidation.validateName(updatedFirstName, "First");
            if (!fNameCheck.isEmpty()) {
                throw new IllegalArgumentException(fNameCheck);
            }
        }
        if (!user.getLname().equals(updatedLastName)) {
            String lNameCheck = UserValidation.validateName(updatedLastName, "Last");
            if (!lNameCheck.isEmpty()) {
                throw new IllegalArgumentException(lNameCheck);
            }
        }
        if (!user.getEmail().equals(updatedEmail)) {
            String emailFormatCheck = UserValidation.validateEmailFormat(updatedEmail);
            String emailExistenceCheck = UserValidation.checkRegisterEmail(userRepository, updatedEmail);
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
     * @param email the email of the user
     * @return the user that has been found in the database
     */
    public User findUserByEmail(String email) {
        List<User> users =  userRepository.findByEmail(email);
        return users.isEmpty() ? null : users.get(0);
    }

    /**
     * Finds the user by id
     * @param id the id of the user
     * @return the user that has been found in the database
     */
    public User findUserById(long id) {
        List<User> users =  userRepository.findById(id);
        return users.isEmpty() ? null : users.get(0);
    }

    /**
     * Updates the password for the specified user after validating the old password, the strength of the new password,
     * and checking that the new password matches the retyped new password.
     *
     * @param user The user whose password is to be updated.
     * @param passwordUpdate An object containing the old password, new password, and retyped new password.
     * @throws UserUpdatePasswordException If any of the validation checks fail.
     */
    public void updateUserPassword(User user, UserPasswordUpdate passwordUpdate) throws UserUpdatePasswordException {
        try {
            // check if the old password matches their current password
            String validatePasswordCorrect = UserValidation.validateOldPasswordCorrect(user, passwordUpdate.getOldPassword());
            if (!validatePasswordCorrect.isEmpty()) {
                throw createOldPasswordError(validatePasswordCorrect);
            }

            // check if the new password is of valid strength
            String passwordStrengthCheck = UserValidation.validatePasswordStrength(passwordUpdate.getNewPassword());
            if (!passwordStrengthCheck.isEmpty()) {
                throw createNewPasswordError(passwordStrengthCheck);
            }

            // check if the new password and the retyped new password matches
            String passwordMatchCheck = UserValidation.validatePasswordMatch(passwordUpdate.getNewPassword(), passwordUpdate.getRetypedNewPassword());
            if (!passwordMatchCheck.isEmpty()) {
                throw createRetypedNewPasswordError(passwordMatchCheck);
            }

            String hashedPassword = PasswordUtil.hashPasswordWithSalt(passwordUpdate.getNewPassword(), PasswordUtil.createSalt());
            user.setPassword(hashedPassword);
            userRepository.save(user);
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }
}
