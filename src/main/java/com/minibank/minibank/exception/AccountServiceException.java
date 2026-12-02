package com.minibank.minibank.exception;

/**
 * Thrown when an account operation fails because of a technical problem,
 * for example a database error.
 */
public class AccountServiceException extends RuntimeException {

    /**
     * Creates the exception with a message and the original error.
     *
     * @param message a clear message about what went wrong
     * @param cause   the original exception that caused the problem
     */
    public AccountServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}