package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.ErrorResponse;
import com.minibank.minibank.dto.RegisterUserRequest;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for registering and reading users.
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Registers a new user.
     *
     * @param request the request containing the email, the password and the full name
     * @return 201 with the created user, or the error from the service (for example 409)
     */
    @PostMapping
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        log.info("Request to register a user");
        try {
            UserResponse response = userService.registerUser(request);
            return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
        } catch (ApiException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while registering user", e);
            return unexpectedError("Something went wrong while registering the user", e);
        }
    }

    /**
     * Returns a user by id.
     *
     * @param id the id of the user
     * @return 200 with the user, or the error from the service (for example 404)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        log.info("Request to get user with id {}", id);
        try {
            UserResponse response = userService.getUser(id);
            return ResponseEntity.status(ApiStatus.OK.getCode()).body(response);
        } catch (ApiException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while getting user {}", id, e);
            return unexpectedError("Something went wrong while getting the user", e);
        }
    }

    /**
     * Turns the error prepared by the service into an HTTP response.
     */
    private ResponseEntity<ErrorResponse> toResponse(ApiException e) {
        ErrorResponse errorResponse = e.getErrorResponse();
        return ResponseEntity.status(errorResponse.status()).body(errorResponse);
    }

    /**
     * Builds a 500 response for an error that the service did not prepare.
     */
    private ResponseEntity<ErrorResponse> unexpectedError(String message, Exception e) {
        ErrorResponse errorResponse = ErrorResponse.of(ApiStatus.INTERNAL_SERVER_ERROR, message, e);
        return ResponseEntity.status(errorResponse.status()).body(errorResponse);
    }
}
