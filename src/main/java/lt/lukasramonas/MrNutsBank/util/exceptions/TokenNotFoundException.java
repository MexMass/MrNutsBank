package lt.lukasramonas.MrNutsBank.util.exceptions;

public class TokenNotFoundException extends RuntimeException {
    public TokenNotFoundException() {
        super("Refresh token invalid or is expired. Please login again.");
    }
}