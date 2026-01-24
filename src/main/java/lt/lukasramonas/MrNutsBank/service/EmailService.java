package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.model.EmailVerification;
import lt.lukasramonas.MrNutsBank.model.User;

public interface EmailService {
    void sendVerificationEmail(User user);
    void resendVerificationEmail(User user);
    EmailVerification findVerificationByUserId(Long id);
    void delete(EmailVerification emailVerification);
}