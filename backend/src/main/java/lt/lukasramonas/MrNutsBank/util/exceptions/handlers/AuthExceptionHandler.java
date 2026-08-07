package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.exceptions.OAuth0ProviderNoEmailException;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenExpiredException;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenNotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.FORBIDDEN)
@Order(1)
public class AuthExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseDto handleBadCredentials(BadCredentialsException ex){
        return new ResponseDto(403, Map.of("error", "Invalid credentials"));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseDto handleDisabledUser(DisabledException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage() + ". Please confirm email."));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseDto handleExpiredToken(ExpiredJwtException ex){
        return new ResponseDto(403 ,Map.of("error", "JWT token expired on " + ex.getClaims().getExpiration() + ". Please refresh."));
    }

    @ExceptionHandler(SignatureException.class)
    public ResponseDto handleSignatureException(SignatureException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage().substring(0, 56) + " Please refresh or login."));
    }

    @ExceptionHandler(MalformedJwtException.class)
    public ResponseDto handleMalformedJwtException(MalformedJwtException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage().substring(0, 26) + " Please refresh or login."));
    }

    @ExceptionHandler(RefreshTokenExpiredException.class)
    public ResponseDto handleExpiredRefreshToken(RefreshTokenExpiredException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(RefreshTokenNotFoundException.class)
    public ResponseDto handleRefreshTokenNotFound(RefreshTokenNotFoundException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(OAuth0ProviderNoEmailException.class)
    public ResponseDto handleOAuth0ProviderContainsNoEmail(OAuth0ProviderNoEmailException ex){
        String registrationId = "your OAuth0 provider";

        if(ex.getMessage().equals("github"))
            registrationId = "GitHub";
        else if(ex.getMessage().equals("google"))
            registrationId = "Google";

        return new ResponseDto(403, Map.of("error", "Could not retrieve email from " + registrationId + ". Email not available or is private. Please use other provider or register manually."));
    }
}