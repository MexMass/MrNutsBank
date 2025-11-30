package lt.lukasramonas.MrNutsBank.util;

import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.FORBIDDEN)
public class AuthExceptionHandler {

    @ExceptionHandler(ExpiredJwtException.class)
    public Map<String,String> handleExpiredToken(ExpiredJwtException ex){
        return Map.of("error", "JWT token expired on " + ex.getClaims().getExpiration() + ". Please login again.");
    }
}
