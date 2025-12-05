package lt.lukasramonas.MrNutsBank.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lt.lukasramonas.MrNutsBank.model.CustomUserDetails;
import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.RefreshTokenRepository;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.ShaUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    RefreshTokenRepository refreshTokenRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    TokenService tokenService;

    @BeforeEach
    public void setup(){
        ReflectionTestUtils.setField(tokenService, "jwtSecret", "ZHVyaW5ndGVzdGluZ2FjY2VwdGFibGVmb29kZm91bmRvdXRoZWRpZG50bGlrZWJhbmFuYQ");
    }

    private User getValidUser(){
        return new User(
                "John Pork",
                "porker",
                "porkpass",
                "john.pork@gmail.com",
                true,
                "USER");
    }

    @Test
    void generateTokensForLogin_whenAuthenticationIsPresent_shouldReturnValidTokens() {
        User user = getValidUser();
        TestingAuthenticationToken authentication = new TestingAuthenticationToken(new CustomUserDetails(user), user.getPassword());

        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));

        Map<String, Object> tokens = tokenService.generateTokensForLogin(authentication);

        // Returns jwtToken & refreshToken keys && their values are not null
        assertTrue(tokens.containsKey("jwtToken") && tokens.get("jwtToken") != null);
        assertTrue(tokens.containsKey("refreshToken") && tokens.get("refreshToken") != null);
        // Validated JwtToken returns UsernamePasswordAuthenticationToken
        assertInstanceOf(UsernamePasswordAuthenticationToken.class, tokenService.validateJwtToken((String) tokens.get("jwtToken")));
    }

    @Test
    void validateJwtToken_whenValidJwtTokenIsPresent_shouldReturnUsernamePasswordAuthenticationToken() {
        // Token with expiry date as 4999/01/01
        String jwtToken = "eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoiVVNFUiIsInN1YiI6InBvcmtlciIsImlhdCI6MTc2NDk0ODc5NSwiZXhwIjo5NTU4NjA0ODAwMH0.H842BzPdbQJx8RzuV2FXxVGbkFvai2C0mKRQNgoHsUNddIgllMFdh4nK1v8Aphy1";

        assertInstanceOf(UsernamePasswordAuthenticationToken.class, tokenService.validateJwtToken(jwtToken));
    }

    @Test
    void validateJwtToken_whenExpiredJwtTokenIsPresent_shouldThrowExpiredJwtException() {
        // Token with expiry date as 2024/01/01
        String jwtToken = "eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoiVVNFUiIsInN1YiI6InBvcmtlciIsImlhdCI6MTc2NDk0ODc5NSwiZXhwIjoxNzA0MDY3MjAwfQ.0IlcXXjPlA5IhJ4mMndnjz3aGZCPbITv-_SwuI5KCc0OWVvRwDGHS3CsN-TZtFns";

        assertThrows(ExpiredJwtException.class, () -> tokenService.validateJwtToken(jwtToken));
    }

    @Test
    void validateJwtToken_whenInvalidSignatureJwtTokenIsPresent_shouldThrowSignatureException() {
        // Token with expiry date as 4999/01/01 & encoded with different jwtSecret
        String jwtToken = "eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoiVVNFUiIsInN1YiI6InBvcmtlciIsImlhdCI6MTc2NDk0ODc5NSwiZXhwIjo5NTU4NjA0ODAwMH0.tyH8ygS7NIobhK_4sWQdoj8nqgkUPXPlvzQ9cOMpBH2QqG_mjXo0Y5zvsX3uykIH";

        assertThrows(SignatureException.class, () -> tokenService.validateJwtToken(jwtToken));
    }

    @Test
    void validateJwtToken_whenMalformedJwtTokenIsPresent_shouldThrowMalformedJwtException() {
        // Token with expiry date as 4999/01/01 & malformed JwtToken (Missing signature)
        String jwtToken = "eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoiVVNFUiIsInN1YiI6InBvcmtlciIsImlhdCI6MTc2NDk0ODc5NSwiZXhwIjo5NTU4NjA0ODAwMH0";

        assertThrows(MalformedJwtException.class, () -> tokenService.validateJwtToken(jwtToken));
    }

    @Test
    void refreshToken_whenRefreshTokenIsPresent_shouldReturnNewRefreshToken() {
        User user = getValidUser();
        String refreshToken = "9ab9c720-5ee1-4b37-a824-602998f7d29e";

        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(refreshTokenRepository.findByToken(ShaUtils.bytesToHex(ShaUtils.digest(refreshToken.getBytes(), "SHA3-256")))).thenReturn(
                Optional.of(new RefreshToken(refreshToken, new Date(System.currentTimeMillis() + 1000*60*60), getValidUser())));

        Map<String, Object> tokens = tokenService.refreshToken(refreshToken);

        // Returns jwtToken & refreshToken keys && their values are not null
        assertTrue(tokens.containsKey("jwtToken") && tokens.get("jwtToken") != null);
        assertTrue(tokens.containsKey("refreshToken") && tokens.get("refreshToken") != null);
        // Validated JwtToken returns UsernamePasswordAuthenticationToken
        assertInstanceOf(UsernamePasswordAuthenticationToken.class, tokenService.validateJwtToken((String) tokens.get("jwtToken")));
    }
}