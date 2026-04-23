package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.CodeEmailRepository;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmailServiceImplIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    EmailServiceImpl emailService;

    @Autowired
    CodeEmailRepository codeEmailRepository;

    @Autowired
    UserRepository userRepository;

    private User saveValidUser(){
        return userRepository.save(new User(
                "John Pork",
                "porkpass",
                "john.pork@gmail.com",
                true,
                "USER"));
    }

    @Test
    void sendVerificationEmail_toValidUser_shouldSaveCodeEmail() {
        User user = saveValidUser();

        emailService.sendVerificationEmail(user);

        List<CodeEmail> codeEmailList = codeEmailRepository.findAll();

        assertTrue(() -> !codeEmailRepository.findAll().isEmpty());
    }

    @Test
    void sendForgotPasswordEmail_toValidUser_shouldSaveCodeEmail() {

        User user = saveValidUser();

        emailService.sendForgotPasswordEmail(user);

        List<CodeEmail> codeEmailList = codeEmailRepository.findAll();

        assertTrue(() -> !codeEmailRepository.findAll().isEmpty());
    }
}