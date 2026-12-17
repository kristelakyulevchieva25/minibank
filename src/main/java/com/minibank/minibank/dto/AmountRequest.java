package com.minibank.minibank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * The amount for a deposit or a withdrawal.
 *
 * @param amount the amount, at least 0.01 with at most 2 digits after the decimal point
 */
public record AmountRequest(
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount
) {
}