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

    @Value("${spring.mail.username}")
    private String mainEmail;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    CodeEmailRepository codeEmailRepository;

    @Override
    public void sendVerificationEmail(User user){
        String token = UUID.randomUUID().toString().substring(0, 6);
        CodeEmail codeEmail = new CodeEmail(token, new Date(System.currentTimeMillis() + 1000L * 60 * verifyEmailExpiry), user, CodeEmailType.EMAIL_VERIFY);
        codeEmailRepository.save(codeEmail);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mainEmail);
        message.setTo(user.getEmail());
        message.setSubject("MrNutsBank - Verify your email");
        message.setText("Use the following code to verify your email address in MrNutsBank: " + token);

        mailSender.send(message);
    }

    @Override
    public void sendForgotPasswordEmail(User user) {
        String token = UUID.randomUUID().toString().substring(0, 6);
        CodeEmail codeEmail = new CodeEmail(token, new Date(System.currentTimeMillis() + 1000L * 60 * passwordResetEmailExpiry), user, CodeEmailType.PASSWORD_RESET);
        codeEmailRepository.save(codeEmail);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mainEmail);
        message.setTo(user.getEmail());
        message.setSubject("MrNutsBank - Reset your password");
        message.setText("Use the following code to reset your password in MrNutsBank: " + token);

        mailSender.send(message);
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