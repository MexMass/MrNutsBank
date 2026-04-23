package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;

public interface EmailService {
    void sendVerificationEmail(User user);
    void sendNewEmailVerification(User user, String newEmail);
    void sendForgotPasswordEmail(User user);
    CodeEmail findByUserIdAndType(Long id, CodeEmailType type);
    void delete(CodeEmail codeEmail);
}