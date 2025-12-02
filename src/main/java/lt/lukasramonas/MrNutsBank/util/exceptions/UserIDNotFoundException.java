package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UserIDNotFoundException extends RuntimeException {
  public UserIDNotFoundException(Long id) {
    super("User with ID " + id + " not found.");
  }
}