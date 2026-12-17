package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when an account does not have enough money for a withdrawal.
 */
public class InsufficientFundsException extends AccountServiceException {

    /**
     * Creates the exception with status 409 and a message that contains the account id.
     *
     * @param accountId the id of the account
     */
    public InsufficientFundsException(Long accountId) {
        super(ApiStatus.CONFLICT, "Account with id " + accountId + " has insufficient funds", null);
    }
}