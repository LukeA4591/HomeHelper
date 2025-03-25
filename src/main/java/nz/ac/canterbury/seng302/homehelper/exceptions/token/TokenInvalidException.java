package nz.ac.canterbury.seng302.homehelper.exceptions.token;

public class TokenInvalidException extends RuntimeException {
    public TokenInvalidException(String message) {
        super(message);
    }
}
