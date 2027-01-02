package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.LoginRequest;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.AuthService;
import com.minibank.minibank.util.ErrorResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for logging in.
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Logs a user in.
     *
     * @return 200 with the token, 401 for wrong data or 403 for a locked user
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        log.info("Request to log in");
        try {
            return ResponseEntity.status(ApiStatus.OK.getCode()).body(authService.login(request));
        } catch (ApiException e) {
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while logging in", e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while logging in", e);
        }
    }
}