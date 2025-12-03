package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UsernameNotFoundException extends RuntimeException {
    public UsernameNotFoundException(String username) {
        super("User not found with username " + username);
    }
}
