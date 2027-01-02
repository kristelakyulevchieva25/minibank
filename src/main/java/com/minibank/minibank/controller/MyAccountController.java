package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.dto.CreateMyAccountRequest;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.AccountService;
import com.minibank.minibank.service.MyAccountService;
import com.minibank.minibank.util.ErrorResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * REST endpoints for the accounts of the logged in user.
 */
@Slf4j
@RestController
@RequestMapping("/me/accounts")
@RequiredArgsConstructor
public class MyAccountController {

    private final MyAccountService myAccountService;
    private final AccountService accountService;

    /**
     * Returns the accounts of the logged in user.
     *
     * @return 200 with the accounts
     */
    @GetMapping
    public ResponseEntity<?> listMyAccounts(Principal principal) {
        log.info("Request to list own accounts");
        try {
            Long userId = Long.valueOf(principal.getName());
            return ResponseEntity.status(ApiStatus.OK.getCode()).body(myAccountService.listAccounts(userId));
        } catch (ApiException e) {
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while listing own accounts", e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while listing the accounts", e);
        }
    }

    /**
     * Opens a new account for the logged in user.
     *
     * @return 201 with the created account
     */
    @PostMapping
    public ResponseEntity<?> createMyAccount(Principal principal,
                                             @Valid @RequestBody CreateMyAccountRequest request) {
        log.info("Request to open own account of type {}", request.type());
        try {
            Long userId = Long.valueOf(principal.getName());
            return ResponseEntity.status(ApiStatus.CREATED.getCode())
                    .body(accountService.createAccount(new CreateAccountRequest(userId, request.type())));
        } catch (ApiException e) {
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while opening own account", e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while creating the account", e);
        }
    }
}