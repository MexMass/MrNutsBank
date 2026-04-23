package lt.lukasramonas.MrNutsBank.util.exceptions;

public class UsedOldPasswordException extends RuntimeException {
  public UsedOldPasswordException() {
    super("Password cannot be an older password");
  }
}
