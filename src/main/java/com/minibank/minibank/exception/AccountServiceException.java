package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.ErrorResponse;

/**
 * Thrown when an account operation fails. It carries the error that is sent to the client.
 */
public class AccountServiceException extends RuntimeException {

    private final ErrorResponse errorResponse;

    /**
     * Creates the exception with status 500, a message and the original error.
     *
     * @param message a clear message about what went wrong
     * @param cause   the original exception that caused the problem
     */
    public AccountServiceException(String message, Throwable cause) {
        this(ApiStatus.INTERNAL_SERVER_ERROR, message, cause);
    }

    /**
     * Creates the exception with a status, a message and the original error.
     *
     * @param status  the HTTP status that the client should receive
     * @param message a clear message about what went wrong
     * @param cause   the original exception that caused the problem, or null
     */
    public AccountServiceException(ApiStatus status, String message, Throwable cause) {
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