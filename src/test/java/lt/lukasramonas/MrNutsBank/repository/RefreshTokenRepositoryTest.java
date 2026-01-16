package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.util.ShaUtils;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UsernameNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RefreshTokenRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    UserRepository userRepository;

    private RefreshToken generateRefreshToken(String username){
        return new RefreshToken(
                ShaUtils.bytesToHex(ShaUtils.digest(UUID.randomUUID().toString().getBytes(), "SHA3-256")), // Hash token using SHA3-256
                new Date(System.currentTimeMillis() + 1000*60*60), // Refresh token expiry window set to 60 minutes
                userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username)));
    }

    private User saveValidUser(int count){
        return userRepository.save(new User(
                "John Pork" + count,
                "porker" + count,
                "porkpass" + count,
                "john.pork" + count + "@gmail.com",
                true,
                "USER"));
    }

    private void assertTokensEqual(RefreshToken token1, RefreshToken token2){
        assertEquals(token1.getToken(), token2.getToken());
        assertEquals(token1.getExpiryDate(),token2.getExpiryDate());
        assertEquals(token1.getUser(), token2.getUser());
    }

    @Test
    public void postgres_ConnectionEstablished(){
        assertTrue(postgres.isCreated());
        assertTrue(postgres.isRunning());
    }

    @Test
    void findByToken_shouldReturn_savedRefreshToken() {
        RefreshToken token = generateRefreshToken(saveValidUser(1).getUsername());
        refreshTokenRepository.save(token);

        assertTokensEqual(token, refreshTokenRepository.findByToken(token.getToken()).orElseThrow(RefreshTokenNotFoundException::new));
    }

    @Test
    void getAllRefreshTokens_shouldReturn_savedRefreshTokens() {
        refreshTokenRepository.saveAll(List.of(
                generateRefreshToken(saveValidUser(1).getUsername()),
                generateRefreshToken(saveValidUser(2).getUsername()),
                generateRefreshToken(saveValidUser(3).getUsername())
                ));

        assertEquals(3, refreshTokenRepository.findAll().size());
    }

    @Test
    void deleteRefreshToken_shouldDelete_savedRefreshToken(){
        RefreshToken refreshToken = generateRefreshToken(saveValidUser(1).getUsername());
        refreshTokenRepository.save(refreshToken);

        refreshTokenRepository.deleteById(refreshToken.getId());

        assertEquals(0, refreshTokenRepository.findAll().size());
    }
}