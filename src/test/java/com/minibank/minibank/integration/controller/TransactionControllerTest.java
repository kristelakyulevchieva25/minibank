package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.TransactionController;
import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotActiveException;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    private static final String VALID_BODY = "{\"amount\":50.00}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private TransactionResponse response(TransactionType type, String balanceAfter) {
        return new TransactionResponse(1L, type, new BigDecimal("50.00"),
                TransactionStatus.SUCCESSFUL, Instant.now(), new BigDecimal(balanceAfter));
    }

    @Test
    void deposit_whenValidRequest_returns201() throws Exception {
        // given
        when(transactionService.deposit(eq(1L), any())).thenReturn(response(TransactionType.DEPOSIT, "150.00"));

        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.balanceAfter").value(150.00));
    }

    @Test
    void deposit_whenAmountIsZero_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void deposit_whenAmountIsNegative_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_whenAmountHasMoreThanTwoDecimals_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10.123}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_whenAmountIsMissing_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_whenAccountNotFound_returns404() throws Exception {
        // given
        when(transactionService.deposit(eq(999L), any())).thenThrow(new AccountNotFoundException(999L));

        // when and then
        mockMvc.perform(post("/accounts/999/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account with id 999 not found"));
    }

    @Test
    void deposit_whenAccountIsNotActive_returns409() throws Exception {
        // given
        when(transactionService.deposit(eq(1L), any())).thenThrow(new AccountNotActiveException(1L));

        // when and then
        mockMvc.perform(post("/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void withdraw_whenValidRequest_returns201() throws Exception {
        // given
        when(transactionService.withdraw(eq(1L), any())).thenReturn(response(TransactionType.WITHDRAWAL, "50.00"));

        // when and then
        mockMvc.perform(post("/accounts/1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("WITHDRAWAL"));
    }

    @Test
    void withdraw_whenInsufficientFunds_returns409() throws Exception {
        // given
        when(transactionService.withdraw(eq(1L), any())).thenThrow(new InsufficientFundsException(1L));

        // when and then
        mockMvc.perform(post("/accounts/1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Account with id 1 has insufficient funds"));
    }

    @Test
    void withdraw_whenAmountIsNegative_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts/1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void withdraw_whenUnexpectedErrorInController_returns500() throws Exception {
        // given
        when(transactionService.withdraw(eq(1L), any())).thenThrow(new IllegalStateException("boom"));

        // when and then
        mockMvc.perform(post("/accounts/1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while withdrawing"));
    }
}