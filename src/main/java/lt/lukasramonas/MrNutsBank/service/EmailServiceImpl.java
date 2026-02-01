package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.CodeEmailRepository;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@Transactional
public class EmailServiceImpl implements EmailService {

    @Value("${custom.email.verify.expiryMinutes}")
    private int verifyEmailExpiry;

    @Value("${custom.email.passwordReset.expiryMinutes}")
    private int passwordResetEmailExpiry;

    private void sendCodeEmail(User user, int expiryMinutes, CodeEmailType type, String subject, String body){

        if(user == null)
            throw new IllegalArgumentException("User not present. Cannot send reset password email");

        String code = UUID.randomUUID().toString().substring(0, 6);
        CodeEmail codeEmail = new CodeEmail(code, new Date(System.currentTimeMillis() + 1000L * 60 * expiryMinutes), user, type);
        codeEmailRepository.save(codeEmail);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mainEmail);
        message.setTo(user.getEmail());
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    @Override
    public void sendVerificationEmail(User user){
        sendCodeEmail(user, verifyEmailExpiry, CodeEmailType.EMAIL_VERIFY, "MrNutsBank - Verify your email", "Use the following code to verify your email address in MrNutsBank: ");
    }

    @Override
    public void sendForgotPasswordEmail(User user) {
        sendCodeEmail(user, passwordResetEmailExpiry, CodeEmailType.PASSWORD_RESET, "MrNutsBank - Reset your password", "Use the following code to reset your password in MrNutsBank: ");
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