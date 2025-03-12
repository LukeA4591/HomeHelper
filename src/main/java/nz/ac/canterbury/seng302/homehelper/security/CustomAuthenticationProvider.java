package nz.ac.canterbury.seng302.homehelper.security;

import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;

/**
 * Custom Authentication Provider class, to allow for handling authentication in any way we see fit.
 * In this case using our existing {@link User}
 * NOTE: a lot of this code was directly taken from the Spring Security Handout on LEARN
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    Logger logger = LoggerFactory.getLogger(RegisterController.class);

    private UserService userService;

    private PasswordUtil passwordUtil = new PasswordUtil();

    @Autowired
    public CustomAuthenticationProvider(UserService userService) {
        super();
        this.userService = userService;
    }

    /**
     * Custom authentication implementation
     * @param authentication An implementation object that must have non-empty email and password
     * @return A new UsernamePasswordAuthenticationToken if email and password are valid with users authorities
     */
    @Override
    public Authentication authenticate(Authentication authentication) {
        String email = String.valueOf(authentication.getName());
        String password = String.valueOf(authentication.getCredentials());

        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            throw new BadCredentialsException("Bad Credentials");
        }

        User user;
        try {
            user = userService.findUserByEmail(email);

            if (user == null) {
                throw new BadCredentialsException("User doesn't exist");
            }

            /* Takes the plaintext password and hashes it with the same salt
               as the hashed password that the user has been stored with in the DB */
            byte[] salt = passwordUtil.getSalt(user.getPassword());
            String hashedEnteredPassword = passwordUtil.hashPasswordWithSalt(password, salt);

            if (!hashedEnteredPassword.equals(user.getPassword())) {
                throw new BadCredentialsException("Invalid username or password");
            }

        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Could not authenticate user", e);
        }
        password = null; // Making sure plaintext is removed from program
        return new UsernamePasswordAuthenticationToken(user.getEmail(), null, user.getAuthorities());
    }

    /**
     * Details which authentication implementations are supported by the custom implentation
     * @param authentication the authentication type we're checking
     * @return
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}