package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UserNoRoleException extends RuntimeException {
    public UserNoRoleException(String username) {
        super("User " + username + " has no role. Please contact administrator.");
    }
}