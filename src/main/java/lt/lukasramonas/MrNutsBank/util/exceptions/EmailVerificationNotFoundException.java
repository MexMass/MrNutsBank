package lt.lukasramonas.MrNutsBank.util.exceptions;

public class EmailVerificationNotFoundException extends RuntimeException {
    public EmailVerificationNotFoundException() {
        super("Email verification not found");
    }
}