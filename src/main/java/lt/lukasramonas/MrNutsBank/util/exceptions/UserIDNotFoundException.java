package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UserIdNotFoundException extends RuntimeException {
  public UserIdNotFoundException(Long id) {
    super("User with id " + id + " not found");
  }
}