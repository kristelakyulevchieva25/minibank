package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.TransactionController;
import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.exception.SameAccountException;
import com.minibank.minibank.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransferControllerTest {

    private static final String VALID_BODY = "{\"toAccountNumber\":\"2222222222\",\"amount\":50.00}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private ResultActions transfer(String body) throws Exception {
        return mockMvc.perform(post("/accounts/1/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void transfer_whenValidRequest_returns201() throws Exception {
        when(transactionService.transfer(eq(1L), eq("2222222222"), any()))
                .thenReturn(new TransactionResponse(1L, TransactionType.TRANSFER, new BigDecimal("50.00"),
                        TransactionStatus.SUCCESSFUL, Instant.now(), new BigDecimal("50.00")));

        transfer(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("TRANSFER"));
    }

    @Test
    void transfer_whenAccountNumberIsBlank_returns400() throws Exception {
        transfer("{\"toAccountNumber\":\"\",\"amount\":50.00}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void transfer_whenAmountIsZero_returns400() throws Exception {
        transfer("{\"toAccountNumber\":\"2222222222\",\"amount\":0}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void transfer_whenSameAccount_returns400() throws Exception {
        when(transactionService.transfer(eq(1L), any(), any())).thenThrow(new SameAccountException());

        transfer(VALID_BODY)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot transfer to the same account"));
    }

    @Test
    void transfer_whenTargetNotFound_returns404() throws Exception {
        when(transactionService.transfer(eq(1L), any(), any()))
                .thenThrow(new AccountNotFoundException("2222222222"));

        transfer(VALID_BODY).andExpect(status().isNotFound());
    }

    @Test
    void transfer_whenNotEnoughMoney_returns409() throws Exception {
        when(transactionService.transfer(eq(1L), any(), any())).thenThrow(new InsufficientFundsException(1L));

        transfer(VALID_BODY).andExpect(status().isConflict());
    }

    @Test
    void transfer_whenUnexpectedError_returns500() throws Exception {
        when(transactionService.transfer(eq(1L), any(), any())).thenThrow(new IllegalStateException("boom"));

        transfer(VALID_BODY)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while transferring"));
    }
}