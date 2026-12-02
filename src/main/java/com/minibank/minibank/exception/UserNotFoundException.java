package com.minibank.minibank.exception;

import com.minibank.minibank.constant.ApiStatus;

/**
 * Thrown when a user with the given id does not exist.
 */
public class UserNotFoundException extends AccountServiceException {

    /**
     * Creates the exception with status 404 and a message that contains the missing user id.
     *
     * @param id the id of the user that was not found
     */
    public UserNotFoundException(Long id) {
        super(ApiStatus.NOT_FOUND, "User with id " + id + " not found", null);
    }
}