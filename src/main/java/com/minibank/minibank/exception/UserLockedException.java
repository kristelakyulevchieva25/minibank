package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a locked user tries to log in.
 */
public class UserLockedException extends AuthServiceException {

    public UserLockedException() {
        super(ApiStatus.FORBIDDEN, "The user is locked. Try again later");
    }
}