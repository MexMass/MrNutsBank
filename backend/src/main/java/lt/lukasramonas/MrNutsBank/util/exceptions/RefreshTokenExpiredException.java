package lt.lukasramonas.MrNutsBank.util.exceptions;

public class RefreshTokenExpiredException extends RuntimeException {
    public RefreshTokenExpiredException() {
        super("Refresh token is expired. Please log in again.");
    }
}