package com.minibank.minibank.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The HTTP statuses that the application returns.
 */
@Getter
@RequiredArgsConstructor
public enum ApiStatus {
    OK(200, "OK"),
    CREATED(201, "Created"),
    NO_CONTENT(204, "No Content"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    CONFLICT(409, "Conflict"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");

    private final int code;
    private final String reason;
}