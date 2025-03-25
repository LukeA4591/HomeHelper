package nz.ac.canterbury.seng302.homehelper.integration;


import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.VerificationTokenRepository;
import nz.ac.canterbury.seng302.homehelper.service.VerificationTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class VerificationTokenTest {

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenService verificationTokenService;

    private LocalDateTime now;
    private VerificationToken verificationToken;
    private VerificationToken expiredVerificationToken;
    private User user;
    private User otherUser;



    @BeforeEach
    public void setUp() {
        now = LocalDateTime.now();

        // User with valid token
        user = new User();
        user.setFname("jane");
        user.setLname("doe");
        user.setEmail("test@test.com");
        user.setPassword("Abc123!!");
        user = userRepository.save(user);

        verificationToken = new VerificationToken();
        verificationToken.setToken("012345");
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(now.plusMinutes(10));

        // User with expired token
        otherUser = new User();
        otherUser.setFname("doe");
        otherUser.setLname("jane");
        otherUser.setEmail("test@testagain.com");
        otherUser.setPassword("123Abc!!");
        otherUser = userRepository.save(otherUser);

        expiredVerificationToken = new VerificationToken();
        expiredVerificationToken.setToken("543210");
        expiredVerificationToken.setUser(otherUser);
        expiredVerificationToken.setExpiryDate(now.minusMinutes(1));

    }

    @Test
    public void savingNewVerificationToken_ValidVerificationToken_TokenSaved() {

        VerificationToken insertedVerificationToken = verificationTokenRepository.save(verificationToken);

        assertNotNull(insertedVerificationToken);
        assertEquals("012345", insertedVerificationToken.getToken());
        assertEquals(now.plusMinutes(10), insertedVerificationToken.getExpiryDate());

    }

    @Test
    public void findingTokensByExpiryDate_ExpiredTokenExists_NonEmptyListReturned() {
        // No need to save the valid token
        verificationTokenRepository.save(verificationToken);

        VerificationToken insertedExpiredVerificationToken = verificationTokenRepository.save(expiredVerificationToken);

        List<VerificationToken> expiredTokens = verificationTokenRepository.findByExpiryDateBefore(now);

        // Checks that only the expired token is found and not the valid one
        assertEquals(1, expiredTokens.size());

        VerificationToken foundToken = expiredTokens.get(0);
        assertEquals(insertedExpiredVerificationToken.getId(), foundToken.getId());
    }

    @Test
    public void deleteTokenByUser_ValidTokenAndUser_TokenDeleted() {
        verificationTokenRepository.save(verificationToken);
        verificationTokenRepository.deleteByUser(user);
        assertFalse(verificationTokenRepository.findByUser(user).isPresent());
    }

    @Test
    public void cleanExpiredVerificationToken_ExpiredToken_TokenRemoved() {
        verificationTokenRepository.save(expiredVerificationToken);
        verificationTokenService.cleanExpiredTokens();
        assertFalse(verificationTokenRepository.findByUser(otherUser).isPresent());
    }

}
