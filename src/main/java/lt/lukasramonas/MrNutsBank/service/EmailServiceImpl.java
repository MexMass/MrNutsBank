package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.model.EmailVerification;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.EmailVerificationRepository;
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
    private int emailVerifyExpiry;

    @Value("${spring.mail.username}")
    private String mainEmail;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    EmailVerificationRepository emailVerificationRepository;

    @Override
    public void sendVerificationEmail(User user){
        String token = UUID.randomUUID().toString().substring(0, 6);
        EmailVerification emailVerification = new EmailVerification(token, new Date(System.currentTimeMillis() + 1000L * 60 * emailVerifyExpiry), user);
        emailVerificationRepository.save(emailVerification);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mainEmail);
        message.setTo(user.getEmail());
        message.setSubject("MrNutsBank - Verify your email");
        message.setText("Use the following code to verify your email address in MrNutsBank: " + token);

        mailSender.send(message);
    }

    @Override
    public void resendVerificationEmail(User user){
        delete(findVerificationByUserId(user.getId()));
        sendVerificationEmail(user);
    }

    @Override
    public EmailVerification findVerificationByUserId(Long id){
        return emailVerificationRepository.findByUserId(id).orElse(null);
    }

    @Override
    public void delete(EmailVerification emailVerification){
        emailVerificationRepository.delete(emailVerification);
    }
}