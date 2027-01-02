package com.minibank.minibank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * The data for a transfer.
 *
 * @param toAccountNumber the number of the account that receives the money
 * @param amount          the amount, at least 0.01 with at most 2 digits after the decimal point
 */
public record TransferRequest(
        @NotBlank String toAccountNumber,
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount
) {
}