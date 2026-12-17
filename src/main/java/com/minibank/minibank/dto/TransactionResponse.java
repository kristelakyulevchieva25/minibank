package com.minibank.minibank.dto;

import com.minibank.minibank.entity.Transaction;
import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * The result of a deposit or a withdrawal.
 */
public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        TransactionStatus status,
        Instant createdAt,
        BigDecimal balanceAfter
) {
    public static TransactionResponse from(Transaction transaction, BigDecimal balanceAfter) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getCreatedAt(),
                balanceAfter
        );
    }
}