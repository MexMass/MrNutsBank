package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.CodeEmailRepository;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@Transactional
public class EmailServiceImpl implements EmailService {

    private final int verifyEmailExpiry;
    private final int passwordResetEmailExpiry;
    private final String mainEmail;
    private final JavaMailSender mailSender;
    private final CodeEmailRepository codeEmailRepository;

    public EmailServiceImpl(@Value("${custom.email.verify.expiryMinutes}") int verifyEmailExpiry,
                            @Value("${custom.email.passwordReset.expiryMinutes}") int passwordResetEmailExpiry,
                            @Value("${spring.mail.username}") String mainEmail,
                            JavaMailSender mailSender,
                            CodeEmailRepository codeEmailRepository) {
        this.verifyEmailExpiry = verifyEmailExpiry;
        this.passwordResetEmailExpiry = passwordResetEmailExpiry;
        this.mainEmail = mainEmail;
        this.mailSender = mailSender;
        this.codeEmailRepository = codeEmailRepository;
    }

    private void sendCodeEmail(User user, String recipient, int expiryMinutes, CodeEmailType type, String subject, String body){

        if(user == null)
            throw new IllegalArgumentException("User not present. Cannot send reset password email");

        String code = UUID.randomUUID().toString().substring(0, 6);
        CodeEmail codeEmail = new CodeEmail(code, new Date(System.currentTimeMillis() + 1000L * 60 * expiryMinutes), user.getId(), type);
        codeEmailRepository.save(codeEmail);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mainEmail);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    @Override
    public void sendVerificationEmail(User user){
        sendCodeEmail(user, user.getEmail(), verifyEmailExpiry, CodeEmailType.EMAIL_VERIFY, "MrNutsBank - Verify your email", "Use the following code to verify your email address in MrNutsBank: ");
    }

    @Override
    public void sendNewEmailVerification(User user, String newEmail){
        sendCodeEmail(user, newEmail, verifyEmailExpiry, CodeEmailType.EMAIL_VERIFY, "MrNutsBank - Verify your new email", "Use the following code to verify your new email address in MrNutsBank: ");
    }

    @Override
    public void sendForgotPasswordEmail(User user) {
        sendCodeEmail(user, user.getEmail(), passwordResetEmailExpiry, CodeEmailType.PASSWORD_RESET, "MrNutsBank - Reset your password", "Use the following code to reset your password in MrNutsBank: ");
    }

    @Override
    public CodeEmail findByUserIdAndType(Long id, CodeEmailType type){
        return codeEmailRepository.findByUserIdAndType(id, type).orElse(null);
    }

    @Override
    public void delete(CodeEmail emailVerification){
        codeEmailRepository.delete(emailVerification);
    }
}