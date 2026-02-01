package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseDto handleIllegalArgumentException(IllegalArgumentException ex){
        return new ResponseDto(400, Map.of("error", ex.getMessage()));
    }

    // Handle empty body submitted in request
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseDto handleNoBodySubmittedInRequest(Exception ex){
        return new ResponseDto(403, Map.of("error", ex.getMessage().split(":")[0], "exception", ex.getClass()));
    }
}