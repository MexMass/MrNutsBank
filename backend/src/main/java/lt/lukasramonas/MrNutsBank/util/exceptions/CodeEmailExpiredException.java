package lt.lukasramonas.MrNutsBank.util.exceptions;

public class CodeEmailExpiredException extends RuntimeException{
    public CodeEmailExpiredException() {
        super("Email code is expired");
    }
}