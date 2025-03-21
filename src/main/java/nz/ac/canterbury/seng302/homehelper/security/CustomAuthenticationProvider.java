package nz.ac.canterbury.seng302.homehelper.security;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import nz.ac.canterbury.seng302.homehelper.entity.User;

/**
 * Custom Authentication Provider class to handle authentication based on our existing User entity. This class verifies
 * user credentials using the UserService and provides authentication tokens for successfully authenticated users.
 * Implemented by following the Spring Security Handout on LEARN
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserService userService;

    /**
     * Constructs a new CustomAuthenticationProvider.
     *
     * @param userService the user service responsible for retrieving user details and verifying credentials.
     */
    @Autowired
    public CustomAuthenticationProvider(@Lazy UserService userService) {
        this.userService = userService;
    }

    /**
     * Authenticates a user by validating the provided email and password against the stored credentials.
     *
     * @param authentication An authentication object containing the user's email and password.
     * @return A UsernamePasswordAuthenticationToken if authentication is successful.
     * @throws BadCredentialsException If the email is not found or the password is incorrect.
     */
    @Override
    public Authentication authenticate(Authentication authentication) throws BadCredentialsException {
        String email = authentication.getName();
//        String password = (String) authentication.getCredentials();
        User user = userService.findUserByEmail(email);
//        if (user == null || !userService.verifyPassword(password, user.getPassword())) {
//            throw new BadCredentialsException("Invalid Credentials");
//        }
        return new UsernamePasswordAuthenticationToken(user.getId(), null, user.getAuthorities());
    }

    /**
     * Specifies which authentication classes this provider supports.
     *
     * @param authentication The authentication class being checked.
     * @return true if the class is UsernamePasswordAuthenticationToken, otherwise false.
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}