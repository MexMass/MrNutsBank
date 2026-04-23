package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.exceptions.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.BAD_REQUEST)
@Order(1)
public class UserExceptionHandler {

    @ExceptionHandler({
            UserIdNotFoundException.class,
            EmailNotFoundException.class
    })
    public ResponseDto handleUserInfoNotFound(RuntimeException ex){
        return new ResponseDto(400 , Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({
            InvalidEmailCodeException.class,
            UserAlreadyEnabledException.class,
            CodeEmailExpiredException.class,
            CodeEmailNotFoundException.class
    })
    public ResponseDto handleBadEmailRequest(RuntimeException ex){
        return new ResponseDto(400, Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UsedOldPasswordException.class)
    public ResponseDto handleUsedOldPassword(UsedOldPasswordException ex){
        return new ResponseDto(400, Map.of("password", ex.getMessage()));
    }

    @ExceptionHandler(UserNoRoleException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseDto handleUserHasNoRole(UserNoRoleException ex){
        return new ResponseDto(500 , Map.of("error", ex.getMessage()));
    }
}