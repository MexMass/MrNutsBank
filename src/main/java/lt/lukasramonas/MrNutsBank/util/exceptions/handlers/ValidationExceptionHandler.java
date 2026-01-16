package lt.lukasramonas.MrNutsBank.util.exceptions.handlers;

import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.exceptions.UsernameBadFormatException;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.BAD_REQUEST)
@Order(1)
public class ValidationExceptionHandler {

    // Bean validation exceptions
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseDto handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors()
                .forEach((error) -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    errors.put(fieldName, errorMessage);
                });
        return new ResponseDto(400, errors);
    }

    // Database exceptions
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseDto handleDatabaseExceptions(DataIntegrityViolationException ex) {
        Map<String, Object> errors = new HashMap<>();
        if (ex.getMessage().contains("users_username_key"))
            errors.put("username", "Username already exists");
        else if (ex.getMessage().contains("users_email_key"))
            errors.put("email", "Email already exists");
        return new ResponseDto(400, errors);
    }

    // Custom username exception
    @ExceptionHandler(UsernameBadFormatException.class)
    public ResponseDto handleUsernameBadFormat(UsernameBadFormatException ex){
        return new ResponseDto(400, Map.of("username", ex.getMessage()));
    }
}