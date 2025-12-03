package lt.lukasramonas.MrNutsBank.util.exceptions;

public class RefreshTokenNotFoundException extends RuntimeException {
    public RefreshTokenNotFoundException() {
        super("Refresh token invalid or is expired. Please login again.");
    }
}