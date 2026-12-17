package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.AmountRequest;
import com.minibank.minibank.dto.ErrorResponse;
import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for deposits and withdrawals.
 */
@Slf4j
@RestController
@RequestMapping("/accounts/{accountId}")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Adds money to an account.
     *
     * @param accountId the id of the account
     * @param request   the request containing the amount
     * @return 201 with the transaction, or the error from the service (for example 404 or 409)
     */
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@PathVariable Long accountId, @Valid @RequestBody AmountRequest request) {
        log.info("Request to deposit {} to account {}", request.amount(), accountId);
        try {
            TransactionResponse response = transactionService.deposit(accountId, request.amount());
            return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
        } catch (ApiException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while depositing to account {}", accountId, e);
            return unexpectedError("Something went wrong while depositing", e);
        }
    }

    /**
     * Takes money from an account.
     *
     * @param accountId the id of the account
     * @param request   the request containing the amount
     * @return 201 with the transaction, or the error from the service (for example 404 or 409)
     */
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable Long accountId, @Valid @RequestBody AmountRequest request) {
        log.info("Request to withdraw {} from account {}", request.amount(), accountId);
        try {
            TransactionResponse response = transactionService.withdraw(accountId, request.amount());
            return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
        } catch (ApiException e) {
            return toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while withdrawing from account {}", accountId, e);
            return unexpectedError("Something went wrong while withdrawing", e);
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