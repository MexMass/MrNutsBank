package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class GeneralExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseDto handleException(Exception ex){
        return new ResponseDto(500, Map.of("error", ex.getMessage(), "exception", ex.getClass()));
    }
}