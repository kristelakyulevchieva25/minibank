package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * Catches the errors from all controllers in one place and turns them into an {@link ErrorResponse}.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles the errors that the services prepared (not found, conflict and so on).
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException e) {
        ErrorResponse body = e.getErrorResponse();
        return ResponseEntity.status(body.status()).body(body);
    }

    /**
     * Handles a request body that fails the @Valid checks. The error lists the wrong fields.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(ApiStatus.BAD_REQUEST, "Validation failed", details);
    }

    /**
     * Handles a missing or unreadable request body and a path value of the wrong type.
     */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        return build(ApiStatus.BAD_REQUEST, "The request is missing data or has data of the wrong type", null);
    }

    /**
     * Handles a path that does not exist.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException e) {
        return build(ApiStatus.NOT_FOUND, "Resource not found", null);
    }

    /**
     * Handles every other error that nobody expected. The details are only logged.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return build(ApiStatus.INTERNAL_SERVER_ERROR, "Something went wrong", null);
    }

    private ResponseEntity<ErrorResponse> build(ApiStatus status, String message, String error) {
        ErrorResponse body = new ErrorResponse(status.getCode(), message, error);
        return ResponseEntity.status(body.status()).body(body);
    }
}