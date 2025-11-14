package lt.lukasramonas.MrNutsBank.util;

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
public class ValidationExceptionHandler {

    // Bean validation exceptions
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors()
                .forEach((error) -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    errors.put(fieldName, errorMessage);
                });
        return errors;
    }

    // Database exceptions
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Map<String, String> handleDatabaseExceptions(DataIntegrityViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        if (ex.getMessage().contains("users_username_key"))
            errors.put("username", "Username already exists");
        else if (ex.getMessage().contains("users_email_key"))
            errors.put("email", "Email already exists");
        return errors;
    }
}
