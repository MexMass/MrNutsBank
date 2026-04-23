package lt.lukasramonas.MrNutsBank.util.exceptions;

public class CodeEmailNotFoundException extends RuntimeException {
    public CodeEmailNotFoundException() {
        super("Code email not found");
    }
}