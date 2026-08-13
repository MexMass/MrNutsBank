package lt.lukasramonas.MrNutsBank.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.RefreshTokenRepository;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.ShaUtils;
import lt.lukasramonas.MrNutsBank.util.exceptions.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class TokenService {

    private final String jwtSecret;
    private final int jwtExpiryMinutes;
    private final int refreshTokenExpiryMinutes;
    private final UserServiceImpl userService;
    private final RefreshTokenRepository refreshTokenRepository;

    public TokenService(@Value("${custom.jwt.Secret}") String jwtSecret,
                        @Value("${custom.jwt.expiryMinutes}") int jwtExpiryMinutes,
                        @Value("${custom.refreshToken.expiryMinutes}") int refreshTokenExpiryMinutes,
                        UserServiceImpl userService,
                        RefreshTokenRepository refreshTokenRepository) {
        this.jwtSecret = jwtSecret;
        this.jwtExpiryMinutes = jwtExpiryMinutes;
        this.refreshTokenExpiryMinutes = refreshTokenExpiryMinutes;
        this.userService = userService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // On login authentication generate both JWT token & refresh token
    public Map<String, Object> generateTokensForLogin(Authentication authentication){
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return Map.of("jwtToken", generateJwtToken(userDetails),"refreshToken", generateRefreshToken(userDetails.getUsername()));
    }

    private String generateJwtToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // Put in the first granted authority (Only 1 role/authority per user by design)
        claims.put("role", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElseThrow(() -> new UserNoRoleException(userDetails.getUsername())));

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L *60* jwtExpiryMinutes)) // JWT token expiry window set to 3 minutes
                .signWith(getKey()).compact();
    }

    public UsernamePasswordAuthenticationToken validateJwtToken(String token) {
        Claims claims = extractAllClaims(token);
        return new UsernamePasswordAuthenticationToken(claims.getSubject(), null, List.of(new SimpleGrantedAuthority((String) claims.get("role"))));
    }

    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private String generateRefreshToken(String email){
        User user = userService.findByEmail(email);

        if(user == null)
            throw new EmailNotFoundException(email);

        String token = UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken(
                ShaUtils.bytesToHex(ShaUtils.digest(token.getBytes(), "SHA3-256")), // Hash token using SHA3-256
                new Date(System.currentTimeMillis() + 1000L * 60 * refreshTokenExpiryMinutes), // Refresh token expiry window set to 2 hours
                user);
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    private void checkRefreshTokenExpired(RefreshToken token){
        if(token.getExpiryDate().before(new Date(System.currentTimeMillis())))
            throw new RefreshTokenExpiredException();
    }

    public Map<String, Object> refreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(ShaUtils.bytesToHex(ShaUtils.digest(token.getBytes(), "SHA3-256"))).orElseThrow(RefreshTokenNotFoundException::new);
        checkRefreshTokenExpired(refreshToken);
        User user = refreshToken.getUser();
        String jwtToken = generateJwtToken(user);
        return Map.of("jwtToken", jwtToken, "refreshToken", generateRefreshToken(user.getUsername()));
    }

    public List<RefreshToken> getAllRefreshTokens(){
        return refreshTokenRepository.findAll();
    }

    public void deleteRefreshTokenByUser_id(Long userId){
    refreshTokenRepository.deleteByUser_id(userId);
    }

    public void deleteRefreshTokenByEmail(String email){
        refreshTokenRepository.deleteByEmail(email);
    }

    public void deleteRefreshTokenById(Long id){
        refreshTokenRepository.deleteById(id);
    }
}