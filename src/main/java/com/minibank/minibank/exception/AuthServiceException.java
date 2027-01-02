package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a login operation fails.
 */
public class AuthServiceException extends ApiException {

    public AuthServiceException(String message, Throwable cause) {
        super(ApiStatus.INTERNAL_SERVER_ERROR, message, cause);
    }

    protected AuthServiceException(ApiStatus status, String message) {
        super(status, message, null);
    }
}