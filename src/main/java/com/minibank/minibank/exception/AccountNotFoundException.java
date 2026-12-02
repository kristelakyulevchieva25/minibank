package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when an account with the given id does not exist.
 */
public class AccountNotFoundException extends AccountServiceException {

    /**
     * Creates the exception with status 404 and a message that contains the missing account id.
     *
     * @param id the id of the account that was not found
     */
    public AccountNotFoundException(Long id) {
        super(ApiStatus.NOT_FOUND, "Account with id " + id + " not found", null);
    }
}