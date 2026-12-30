package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.AmountRequest;
import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.dto.TransferRequest;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.TransactionService;
import com.minibank.minibank.util.ErrorResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for deposits, withdrawals and transfers.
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
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while depositing to account {}", accountId, e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while depositing", e);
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
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while withdrawing from account {}", accountId, e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while withdrawing", e);
        }
    }

    /**
     * Moves money from this account to another one.
     *
     * @param accountId the id of the account that sends the money
     * @param request   the request containing the target account number and the amount
     * @return 201 with the transaction, or the error from the service (for example 400, 404 or 409)
     */
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@PathVariable Long accountId, @Valid @RequestBody TransferRequest request) {
        log.info("Request to transfer {} from account {}", request.amount(), accountId);
        try {
            TransactionResponse response =
                    transactionService.transfer(accountId, request.toAccountNumber(), request.amount());
            return ResponseEntity.status(ApiStatus.CREATED.getCode()).body(response);
        } catch (ApiException e) {
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while transferring from account {}", accountId, e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while transferring", e);
        }
    }
}