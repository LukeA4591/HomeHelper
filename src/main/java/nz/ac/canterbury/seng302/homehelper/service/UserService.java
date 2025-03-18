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
import java.util.Objects;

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

    private UserValidation userValidation;

    /**
     * Constructs a {@code UserService} with the user repository
     * @param userRepository the repository for handling users
     */
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userValidation = new UserValidation();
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
            throw new IllegalArgumentException(emailFormatCheck);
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
    public void validateUserForSignIn(User user) throws IllegalArgumentException, InvalidKeySpecException, NoSuchAlgorithmException {
        String emailFormatCheck = userValidation.validateEmailFormat(user.getEmail());
        String emailExistenceCheck = userValidation.checkLoginEmail(userRepository, user.getEmail());
        if (!emailFormatCheck.isEmpty()) {
            throw new IllegalArgumentException(emailFormatCheck);
        }
        if (!emailExistenceCheck.isEmpty()) {
            throw new IllegalArgumentException(emailExistenceCheck);
        }

        User userFromDB = userRepository.findByEmail(user.getEmail()).get(0);
        String hash = userFromDB.getPassword();
        byte[] salt = PasswordUtil.getSalt(hash);
        String newHash = PasswordUtil.hashPasswordWithSalt(user.getPassword(), salt);
        if (!Objects.equals(hash, newHash)) {
            throw new IllegalArgumentException("The email address is unknown, or the password is invalid.");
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
            user.setFname(updatedFirstName);
        }
        if (!user.getLname().equals(updatedLastName)) {
            String lNameCheck = userValidation.validateName(updatedLastName, "Last");
            if (!lNameCheck.isEmpty()) {
                throw new IllegalArgumentException(lNameCheck);
            }
            user.setLname(updatedLastName);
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
            user.setEmail(updatedEmail);
        }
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
     * Updates the password for the specified user after validating the old password, the strength of the new password,
     * and checking that the new password matches the retyped new password.
     *
     * @param user The user whose password is to be updated.
     * @param passwordUpdate An object containing the old password, new password, and retyped new password.
     * @throws UserUpdatePasswordException If any of the validation checks fail.
     */
    public void updateUserPassword(User user, UserPasswordUpdate passwordUpdate) throws UserUpdatePasswordException {
        // check if the old password matches their current password
        if (!PasswordUtil.verifyPassword(passwordUpdate.getOldPassword(), user.getPassword())) {
            throw createOldPasswordError("Your old password is incorrect");
        }

        // check if the new password is of valid strength
        String passwordStrengthCheck = userValidation.validatePasswordStrength(passwordUpdate.getNewPassword());
        if (!passwordStrengthCheck.isEmpty()) {
            throw createRetypedNewPasswordError("Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character");
        }

        // check if the new password and the retyped new password matches
        if (!passwordUpdate.getNewPassword().equals(passwordUpdate.getRetypedNewPassword())) {
            throw createNewPasswordError("The new passwords do not match");
        }

        try {
            String hashedPassword = PasswordUtil.hashPasswordWithSalt(passwordUpdate.getNewPassword(), PasswordUtil.createSalt());
            user.setPassword(hashedPassword);
            userRepository.save(user);
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }
}
