package lt.lukasramonas.MrNutsBank.util;

import io.jsonwebtoken.ExpiredJwtException;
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
        return new ResponseDto(403, Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseDto handleDisabledUser(DisabledException ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseDto handleExpiredToken(ExpiredJwtException ex){
        return new ResponseDto(403 ,Map.of("error", "JWT token expired on " + ex.getClaims().getExpiration() + ". Please refresh."));
    }
}