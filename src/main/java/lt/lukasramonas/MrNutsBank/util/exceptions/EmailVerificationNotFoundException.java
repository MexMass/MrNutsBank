package lt.lukasramonas.MrNutsBank.util.exceptions;

public class EmailVerificationNotFoundException extends RuntimeException {
    public EmailVerificationNotFoundException(String message) {
        super(message);
    }
}