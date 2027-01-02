package com.minibank.minibank.dto;

import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * One row of the transaction history.
 */
public record TransactionHistoryItem(
        Long id,
        TransactionType type,
        TransactionStatus status,
        BigDecimal amount,
        Instant createdAt,
        String fromAccountNumber,
        String toAccountNumber
) {
}