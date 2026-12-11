package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for creating and reading bank accounts. Errors are handled by the GlobalExceptionHandler.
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
     * @return 201 with the created account
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        log.info("Request to create account of type {}", request.type());
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
    }

    /**
     * Returns an account by its id.
     *
     * @param id the id of the account
     * @return 200 with the account
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        log.info("Request to get account with id {}", id);
        return ResponseEntity.status(ApiStatus.OK.getCode()).body(accountService.getAccount(id));
    }

    /**
     * Returns all accounts.
     *
     * @return 200 with the list of accounts
     */
    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts() {
        log.info("Request to list all accounts");
        return ResponseEntity.status(ApiStatus.OK.getCode()).body(accountService.listAccounts());
    }
}