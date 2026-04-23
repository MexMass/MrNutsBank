package lt.lukasramonas.MrNutsBank.util.exceptions;

public class EmailNotFoundException extends RuntimeException {
    public EmailNotFoundException(String email) {
        super("User not found with email " + email);
    }
}