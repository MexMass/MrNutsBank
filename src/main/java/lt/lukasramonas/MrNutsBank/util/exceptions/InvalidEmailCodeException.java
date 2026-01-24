package lt.lukasramonas.MrNutsBank.util.exceptions;

public class InvalidEmailCodeException extends RuntimeException {
    public InvalidEmailCodeException() {
        super("Email code is not valid");
    }
}