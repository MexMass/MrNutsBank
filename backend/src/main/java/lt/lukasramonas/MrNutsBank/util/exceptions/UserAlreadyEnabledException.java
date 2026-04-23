package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UserAlreadyEnabledException extends RuntimeException {
    public UserAlreadyEnabledException() {
        super("User is already enabled");
    }
}
