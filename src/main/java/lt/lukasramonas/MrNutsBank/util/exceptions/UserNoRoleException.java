package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UserNoRoleException extends RuntimeException {
    public UserNoRoleException(String email) {
        super("User " + email + " has no role. Please contact administrator.");
    }
}