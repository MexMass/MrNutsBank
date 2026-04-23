package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.CodeEmailRepository;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    CodeEmailRepository codeEmailRepository;

    @Mock
    JavaMailSender mailSender;

    EmailServiceImpl emailService;

    @BeforeEach
    void setup() {
        emailService = new EmailServiceImpl(
                720,
                720,
                "testemail@email.com",
                mailSender,
                codeEmailRepository);
    }

    private User getValidUser(){
        User user = new User(
                "John Pork",
                "porkpass",
                "john.pork@gmail.com",
                true,
                "USER");
        user.setId(1L);
        return user;
    }

    @Test
    void sendVerificationEmail_toNullUser_shouldThrow() {
        assertThrows(IllegalArgumentException.class,() -> emailService.sendVerificationEmail(null));
    }

    @Test
    void sendVerificationEmail_toValidUser_shouldCallSaveAndSend() {
        User user = getValidUser();

        verify(codeEmailRepository).save(argThat(codeEmail ->
                codeEmail.getUser().equals(user)  &&
                        codeEmail.getType() == CodeEmailType.EMAIL_VERIFY &&
                        codeEmail.getExpiryDate().after(new Date())));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendForgotPasswordEmail_toNullUser_shouldThrow() {
        assertThrows(IllegalArgumentException.class,() -> emailService.sendForgotPasswordEmail(null));
    }

    @Test
    void sendForgotPasswordEmail_toValidUser_shouldCallSaveAndSend() {
        User user = getValidUser();

        verify(codeEmailRepository).save(argThat(codeEmail ->
                codeEmail.getUser().equals(user) &&
                codeEmail.getType() == CodeEmailType.PASSWORD_RESET &&
                codeEmail.getExpiryDate().after(new Date())));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}