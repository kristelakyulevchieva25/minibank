package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when an account does not exist.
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

    /**
     * Creates the exception with status 404 and a message that contains the missing account number.
     *
     * @param accountNumber the number of the account that was not found
     */
    public AccountNotFoundException(String accountNumber) {
        super(ApiStatus.NOT_FOUND, "Account with number " + accountNumber + " not found", null);
    }
}