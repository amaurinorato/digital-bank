package br.com.renner.digitalbank.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {

    record ErrorResponse(Instant timestamp, int status, String message, String field) {
    }

    @ExceptionHandler(NotFoundException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorResponse notFound(NotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class) @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    ErrorResponse business(BusinessException e) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalid(MethodArgumentNotValidException e) {
        var violation = e.getBindingResult().getFieldError();
        return error(HttpStatus.BAD_REQUEST, violation.getDefaultMessage(), violation.getField());
    }

    private ErrorResponse error(HttpStatus status, String message) { return error(status, message, null); }
    private ErrorResponse error(HttpStatus status, String message, String field) { return new ErrorResponse(Instant.now(), status.value(), message, field); }
}
