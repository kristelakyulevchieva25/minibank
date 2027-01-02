package com.minibank.minibank.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.dto.TransactionHistoryFilter;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.ApiException;
import com.minibank.minibank.service.TransactionHistoryService;
import com.minibank.minibank.util.ErrorResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * REST endpoint for the transaction history.
 */
@Slf4j
@RestController
@RequestMapping("/accounts/{accountId}/transactions")
@RequiredArgsConstructor
public class TransactionHistoryController {

    private final TransactionHistoryService transactionHistoryService;

    /**
     * Returns one page of the history of an account.
     *
     * @return 200 with the page, or the error from the service (for example 404)
     */
    @GetMapping
    public ResponseEntity<?> getHistory(
            @PathVariable Long accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Request to get history of account {}", accountId);
        try {
            TransactionHistoryFilter filter = new TransactionHistoryFilter(from, to, minAmount, maxAmount, type);
            return ResponseEntity.status(ApiStatus.OK.getCode())
                    .body(transactionHistoryService.getHistory(accountId, filter, page, size));
        } catch (ApiException e) {
            return ErrorResponseUtil.toResponse(e);
        } catch (Exception e) {
            log.error("Unexpected error while getting history of account {}", accountId, e);
            return ErrorResponseUtil.unexpectedError("Something went wrong while getting the history", e);
        }
    }
}