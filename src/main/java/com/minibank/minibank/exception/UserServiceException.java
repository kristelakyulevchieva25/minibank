package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a user operation fails.
 */
public class UserServiceException extends ApiException {

    /**
     * Creates the exception with status 500, a message and the original error.
     *
     * @param message a clear message about what went wrong
     * @param cause   the original exception that caused the problem
     */
    public UserServiceException(String message, Throwable cause) {
        super(ApiStatus.INTERNAL_SERVER_ERROR, message, cause);
    }
}
