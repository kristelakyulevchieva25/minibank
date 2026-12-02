package com.minibank.minibank.dto;

import com.minibank.minibank.constant.ApiStatus;

/**
 * The error that is sent to the client.
 *
 * @param status  the HTTP status code, for example 404
 * @param message a clear message for the user
 * @param error   the technical message of the original error, or null if there is none
 */
public record ErrorResponse(int status, String message, String error) {

    /**
     * Creates an error response from a status, a message and the original error.
     *
     * @param status  the HTTP status
     * @param message a clear message for the user
     * @param cause   the original error, or null
     * @return the new error response
     */
    public static ErrorResponse of(ApiStatus status, String message, Throwable cause) {
        String error = cause == null ? null : cause.getMessage();
        return new ErrorResponse(status.getCode(), message, error);
    }
}