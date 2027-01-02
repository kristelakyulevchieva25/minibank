package com.minibank.minibank.dto;

import com.minibank.minibank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The optional filters of the transaction history.
 */
public record TransactionHistoryFilter(
        LocalDate from,
        LocalDate to,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        TransactionType type
) {
}