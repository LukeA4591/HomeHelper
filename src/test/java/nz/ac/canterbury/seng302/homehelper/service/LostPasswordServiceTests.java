package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.TokenExpiredException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException;
import nz.ac.canterbury.seng302.homehelper.exceptions.token.TokenInvalidException;
import nz.ac.canterbury.seng302.homehelper.repository.LostPasswordTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LostPasswordServiceTests {

    @Mock
    private EmailService emailService;

    @Mock
    private UserService userService;

    @Mock
    private LostPasswordTokenRepository lostPasswordTokenRepository;

    @InjectMocks
    private LostPasswordService lostPasswordService;

    private User testUser;
    private LostPasswordToken validToken;
    private LostPasswordToken expiredToken;
    private final String tokenString = "f1942f97-dc04-45e3-9c2f-2bb452bd7021";
    private final UUID token = UUID.fromString(tokenString);

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("test@example.com");

        validToken = new LostPasswordToken(testUser, LocalDateTime.now().plusMinutes(10));
        expiredToken = new LostPasswordToken(testUser, LocalDateTime.now().minusMinutes(10));
    }

    // createLostPasswordToken(User)
    @Test
    void testCreateLostPasswordToken_WhenNoExistingToken_ThenTokenIsCreatedAndSaved() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.empty());
        when(lostPasswordTokenRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<LostPasswordToken> optionalLostPasswordToken = lostPasswordService.createLostPasswordToken(testUser);
        assertTrue(optionalLostPasswordToken.isPresent());
        verify(lostPasswordTokenRepository, times(1)).save(optionalLostPasswordToken.get());
    }

    @Test
    void testCreateLostPasswordToken_WhenExistingValidToken_ThenNoNewTokenCreated() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.of(validToken));

        Optional<LostPasswordToken> optionalLostPasswordToken = lostPasswordService.createLostPasswordToken(testUser);
        assertTrue(optionalLostPasswordToken.isEmpty());
        verify(lostPasswordTokenRepository, times(0)).save(any());
    }

    @Test
    void testCreateLostPasswordToken_WhenExistingExpiredToken_ThenDeleteExpiredTokenAndNewTokenCreatedAndSaved() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.of(expiredToken));
        when(lostPasswordTokenRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<LostPasswordToken> optionalLostPasswordToken = lostPasswordService.createLostPasswordToken(testUser);
        assertTrue(optionalLostPasswordToken.isPresent());
        verify(lostPasswordTokenRepository, times(1)).delete(expiredToken);
        verify(lostPasswordTokenRepository, times(1)).save(optionalLostPasswordToken.get());
    }

    // findLostPasswordToken(UUID)
    @Test
    void testFindLostPasswordTokenByUUID_WhenNoTokenExists_ThenReturnEmptyOptional() {
        when(lostPasswordTokenRepository.findById(token))
                .thenReturn(Optional.empty());

        assertEquals(Optional.empty(), lostPasswordService.findLostPasswordToken(token));
    }

    @Test
    void testFindLostPasswordTokenByUUID_WhenTokenExpired_ThenRemoveAndReturnEmptyOptional() {
        when(lostPasswordTokenRepository.findById(token))
                .thenReturn(Optional.of(expiredToken));

        assertEquals(Optional.empty(), lostPasswordService.findLostPasswordToken(token));
    }

    @Test
    void testFindLostPasswordTokenByUUID_WhenValidTokenExists_ThenReturnOptionalWithToken() {
        when(lostPasswordTokenRepository.findById(token))
                .thenReturn(Optional.of(validToken));

        assertEquals(Optional.of(validToken), lostPasswordService.findLostPasswordToken(token));
    }

    // findLostPasswordToken(User)
    @Test
    void testFindLostPasswordTokenByUser_WhenNoTokenExists_ThenReturnEmptyOptional() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.empty());

        assertEquals(Optional.empty(), lostPasswordService.findLostPasswordToken(testUser));
    }

    @Test
    void testFindLostPasswordTokenByUser_WhenTokenExpired_ThenRemoveAndReturnEmptyOptional() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.of(expiredToken));

        assertEquals(Optional.empty(), lostPasswordService.findLostPasswordToken(testUser));
        verify(lostPasswordTokenRepository, times(1)).delete(expiredToken);
    }

    @Test
    void testFindLostPasswordTokenByUser_WhenValidTokenExists_ThenReturnOptionalWithToken() {
        when(lostPasswordTokenRepository.findByUser(testUser))
                .thenReturn(Optional.of(validToken));

        assertEquals(Optional.of(validToken), lostPasswordService.findLostPasswordToken(testUser));
        verify(lostPasswordTokenRepository, times(0)).delete(expiredToken);
    }

    // findLostPasswordToken(String)
    @Test
    void testFindLostPasswordToken_WhenTokenIsNull_ThenThrowTokenInvalidException() {
        String token = null;
        assertThrows(TokenInvalidException.class, () -> lostPasswordService.findLostPasswordToken(token));
    }

    @Test
    void testFindLostPasswordToken_WhenTokenIsNonUUID_ThenThrowTokenInvalidException() {
        String token = "ABC123";
        assertThrows(TokenInvalidException.class, () -> lostPasswordService.findLostPasswordToken(token));
    }

    @Test
    void testFindLostPasswordToken_WhenTokenExpired_ThenThrowTokenExpiredException() {
        when(lostPasswordTokenRepository.findById(token))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(TokenExpiredException.class, () -> lostPasswordService.findLostPasswordToken(tokenString));
    }

    @Test
    void testFindLostPasswordToken_WhenValidTokenExists_ThenReturnToken() {
        when(lostPasswordTokenRepository.findById(token))
                .thenReturn(Optional.of(validToken));

        assertEquals(validToken, lostPasswordService.findLostPasswordToken(tokenString));
    }
}
