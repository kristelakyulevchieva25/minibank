package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a user tries to register with an email that is already used.
 */
public class EmailAlreadyExistsException extends ApiException {

    /**
     * Creates the exception with status 409 and a message that contains the email.
     *
     * @param email the email that already exists
     */
    public EmailAlreadyExistsException(String email) {
        super(ApiStatus.CONFLICT, "User with email " + email + " already exists", null);
    }
}
