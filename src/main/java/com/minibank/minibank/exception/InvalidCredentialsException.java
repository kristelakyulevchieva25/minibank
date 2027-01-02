package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when the email or the password is wrong.
 */
public class InvalidCredentialsException extends AuthServiceException {

    public InvalidCredentialsException() {
        super(ApiStatus.UNAUTHORIZED, "Wrong email or password");
    }
}