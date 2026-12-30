package com.minibank.minibank.dto;

import com.minibank.minibank.constant.ApiStatus;

/**
 * The error that is sent to the client.
 *
 * @param status  the HTTP status code, for example 404
 * @param message a clear message for the user
 * @param error   the technical message of the original error, or null if there is none or the status is 500
 */
public record ErrorResponse(int status, String message, String error) {

    /**
     * Creates an error response from a status, a message and the original error.
     * For status 500 the original error is hidden, so internal details are not sent to the client.
     *
     * @param status  the HTTP status
     * @param message a clear message for the user
     * @param cause   the original error, or null
     * @return the new error response
     */
    public static ErrorResponse of(ApiStatus status, String message, Throwable cause) {
        boolean hideDetails = cause == null || status == ApiStatus.INTERNAL_SERVER_ERROR;
        String error = hideDetails ? null : cause.getMessage();
        return new ErrorResponse(status.getCode(), message, error);
    }
}