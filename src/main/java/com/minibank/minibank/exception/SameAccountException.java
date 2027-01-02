package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a transfer has the same source and target account.
 */
public class SameAccountException extends AccountServiceException {

    /**
     * Creates the exception with status 400.
     */
    public SameAccountException() {
        super(ApiStatus.BAD_REQUEST, "Cannot transfer to the same account", null);
    }
}