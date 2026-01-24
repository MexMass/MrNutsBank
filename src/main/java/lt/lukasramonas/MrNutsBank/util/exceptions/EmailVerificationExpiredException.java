package lt.lukasramonas.MrNutsBank.util.exceptions;

public class EmailVerificationExpiredException extends RuntimeException{
    public EmailVerificationExpiredException() {
        super("Email verification code is expired");
    }
}