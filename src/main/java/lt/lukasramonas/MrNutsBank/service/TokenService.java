package lt.lukasramonas.MrNutsBank.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lt.lukasramonas.MrNutsBank.model.CustomUserDetails;
import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.RefreshTokenRepository;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenExpiredException;
import lt.lukasramonas.MrNutsBank.util.exceptions.TokenNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UserIDNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UserNoRoleException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class TokenService {

    @Value("${mrnutsbanks.jwtSecret}")
    private String jwtSecret;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    // On login authentication generate both JWT token & refresh token
    public Map<String, String> generateTokensForLogin(Authentication authentication){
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
                .expiration(new Date(System.currentTimeMillis() + 1000*60*3))
                .signWith(getKey()).compact();
    }

    public UsernamePasswordAuthenticationToken validateToken(String token) {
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

    private String generateRefreshToken(String username){
        RefreshToken newRefreshToken = new RefreshToken(
                UUID.randomUUID().toString(),
                new Date(System.currentTimeMillis() + 1000*60*1), // Refresh token expiry window set to 60 minutes
                userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found with username " + username)));
        refreshTokenRepository.save(newRefreshToken);
        return newRefreshToken.getToken();
    }

    private void checkRefreshTokenExpired(RefreshToken token){
        if(token.getExpiryDate().before(new Date(System.currentTimeMillis())))
            throw new RefreshTokenExpiredException();
    }

    public Map<String, String> refreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(TokenNotFoundException::new);
        checkRefreshTokenExpired(refreshToken);
        User user = userRepository.findById(refreshToken.getUser().getId()).orElseThrow(() -> new UserIDNotFoundException(refreshToken.getUser().getId()));
        String jwtToken = generateJwtToken(new CustomUserDetails(user));
        return Map.of("jwtToken", jwtToken, "refreshToken", generateRefreshToken(user.getUsername()));
    }
}