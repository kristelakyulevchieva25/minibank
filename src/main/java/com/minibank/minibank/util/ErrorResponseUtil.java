package com.minibank.minibank.util;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.ErrorResponse;
import com.minibank.minibank.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

/**
 * Builds the error responses that all controllers return.
 */
@Slf4j
public final class ErrorResponseUtil {

    private ErrorResponseUtil() {
    }

    /**
     * Turns the error prepared by the service into an HTTP response.
     *
     * @param e the exception from the service
     * @return the response with the status and the error from the exception
     */
    public static ResponseEntity<ErrorResponse> toResponse(ApiException e) {
        ErrorResponse errorResponse = e.getErrorResponse();
        log.info("Returning error response with status {}", errorResponse.status());
        return ResponseEntity.status(errorResponse.status()).body(errorResponse);
    }

    /**
     * Builds a 500 response for an error that the service did not prepare.
     *
     * @param message the message for the client
     * @param e       the unexpected exception
     * @return the 500 response
     */
    public static ResponseEntity<ErrorResponse> unexpectedError(String message, Exception e) {
        log.info("Returning response for an unexpected error");
        ErrorResponse errorResponse = ErrorResponse.of(ApiStatus.INTERNAL_SERVER_ERROR, message, e);
        return ResponseEntity.status(errorResponse.status()).body(errorResponse);
    }
}