package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.exceptions.UserIdNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UserNoRoleException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@Order(1)
public class UserExceptionHandler {

    @ExceptionHandler({
            UserIdNotFoundException.class,
            UsernameNotFoundException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseDto handleUserIdNotFound(RuntimeException ex){
        return new ResponseDto(403 , Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UserNoRoleException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseDto handleUserHasNoRole(UserNoRoleException ex){
        return new ResponseDto(500 , Map.of("error", ex.getMessage()));
    }
}