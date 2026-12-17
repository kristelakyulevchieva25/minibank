package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when an operation is not allowed because the account is not active or is frozen.
 */
public class AccountNotActiveException extends AccountServiceException {

    /**
     * Creates the exception with status 409 and a message that contains the account id.
     *
     * @param accountId the id of the account
     */
    public AccountNotActiveException(Long accountId) {
        super(ApiStatus.CONFLICT, "Account with id " + accountId + " is not active or is frozen", null);
    }
}