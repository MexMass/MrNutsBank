package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class GeneralExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Map<String,String> handleException(RuntimeException ex){
        return Map.of("error", ex.getMessage());
    }
}