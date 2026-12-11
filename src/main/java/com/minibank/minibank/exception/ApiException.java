package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.ErrorResponse;

/**
 * Base class for all errors that are sent to the client. It carries the prepared error response.
 */
public class ApiException extends RuntimeException {

    private final ErrorResponse errorResponse;

    /**
     * Creates the exception with a status, a message and the original error.
     *
     * @param status  the HTTP status that the client should receive
     * @param message a clear message about what went wrong
     * @param cause   the original exception that caused the problem, or null
     */
    public ApiException(ApiStatus status, String message, Throwable cause) {
        super(message, cause);
        this.errorResponse = ErrorResponse.of(status, message, cause);
    }

    /**
     * Returns the error that is sent to the client.
     *
     * @return the error response
     */
    public ErrorResponse getErrorResponse() {
        return errorResponse;
    }
}