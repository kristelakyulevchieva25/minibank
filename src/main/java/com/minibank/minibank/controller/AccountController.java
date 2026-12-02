package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.dto.ErrorResponse;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for creating and reading bank accounts.
 */
@Slf4j
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * Creates a new account.
     *
     * @param request the request containing the account type
     * @return 201 with the created account, or the error from the service
     */
    @PostMapping
    public ResponseEntity<?> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        log.info("Request to create account of type {}", request.type());
        try {
            AccountResponse response = accountService.createAccount(request);
            return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
        } catch (AccountServiceException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while creating account", e);
            return unexpectedError("Something went wrong while creating the account", e);
        }
    }

    /**
     * Returns an account by its id.
     *
     * @param id the id of the account
     * @return 200 with the account, or the error from the service (for example 404)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAccount(@PathVariable Long id) {
        log.info("Request to get account with id {}", id);
        try {
            AccountResponse response = accountService.getAccount(id);
            return ResponseEntity.status(ApiStatus.OK.getCode()).body(response);
        } catch (AccountServiceException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while getting account {}", id, e);
            return unexpectedError("Something went wrong while getting the account", e);
        }
    }

    /**
     * Returns all accounts.
     *
     * @return 200 with the list of accounts, or the error from the service
     */
    @GetMapping
    public ResponseEntity<?> listAccounts() {
        log.info("Request to list all accounts");
        try {
            return ResponseEntity.status(ApiStatus.OK.getCode()).body(accountService.listAccounts());
        } catch (AccountServiceException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while listing accounts", e);
            return unexpectedError("Something went wrong while listing the accounts", e);
        }
    }

    /**
     * Turns the error prepared by the service into an HTTP response.
     */
    private ResponseEntity<ErrorResponse> toResponse(AccountServiceException e) {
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