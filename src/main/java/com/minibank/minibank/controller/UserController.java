package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.RegisterUserRequest;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.UserService;
import com.minibank.minibank.util.ErrorResponseUtil;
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
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while registering user", e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while registering the user", e);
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
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while getting user {}", id, e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while getting the user", e);
        }
    }
}