package nz.ac.canterbury.seng302.homehelper.utility;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.Objects;

public class PasswordUtil {
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int ITERATION_COUNT = 1000;

    /**
     * makes a salt for our password hash
     * makes all hashes unique including same password
     * helps protect from attacks
     * @return the salt
     */
    public static byte[] createSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    /**
     * Hashes password with salt and stores it.
     * Uses PBKDF2 for secure hashing.
     * @param password password to be hashed.
     * @return The hashed password.
     */
    public static String hashPasswordWithSalt(String password, byte[] salt) throws InvalidKeySpecException, NoSuchAlgorithmException {
        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
        KeySpec spec = new PBEKeySpec(new String(passwordBytes, StandardCharsets.UTF_8).toCharArray(), salt, ITERATION_COUNT, HASH_LENGTH * 8);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        byte[] saltAndHash = new byte[SALT_LENGTH + hash.length];
        System.arraycopy(salt, 0, saltAndHash, 0, SALT_LENGTH);
        System.arraycopy(hash, 0, saltAndHash, SALT_LENGTH, hash.length);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(saltAndHash);
    }

    /**
     * Gets the salted from stored hashed password.
     * Separates it out using arraycopy().
     * @param storedHash Base64-encoded string containing the salt and hash.
     * @return the salt.
     */
    public static byte[] getSalt(String storedHash) {
        byte[] decodedBytes = Base64.getUrlDecoder().decode(storedHash);
        byte[] salt = new byte[SALT_LENGTH];
        System.arraycopy(decodedBytes, 0, salt, 0, SALT_LENGTH);
        return salt;
    }

    public static boolean verifyPassword(String password, String storedHash) {
        byte[] salt = getSalt(storedHash);
        try {
            String passwordHash = hashPasswordWithSalt(password, salt);
            return Objects.equals(storedHash, passwordHash);
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            return false;
        }
    }
}
