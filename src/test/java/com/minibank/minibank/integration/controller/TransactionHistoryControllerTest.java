package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.TransactionHistoryController;
import com.minibank.minibank.dto.PageResponse;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.service.TransactionHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionHistoryController.class)
class TransactionHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionHistoryService transactionHistoryService;

    @Test
    void getHistory_whenAccountExists_returns200() throws Exception {
        when(transactionHistoryService.getHistory(eq(1L), any(), eq(0), eq(10)))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/accounts/1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getHistory_withFilters_returns200() throws Exception {
        when(transactionHistoryService.getHistory(eq(1L), any(), eq(1), eq(5)))
                .thenReturn(new PageResponse<>(List.of(), 1, 5, 0, 0));

        mockMvc.perform(get("/accounts/1/transactions?from=2026-12-01&to=2026-12-31"
                        + "&minAmount=1&maxAmount=100&type=DEPOSIT&page=1&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    void getHistory_whenAccountIsMissing_returns404() throws Exception {
        when(transactionHistoryService.getHistory(eq(1L), any(), anyInt(), anyInt()))
                .thenThrow(new AccountNotFoundException(1L));

        mockMvc.perform(get("/accounts/1/transactions"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHistory_whenDateIsInvalid_returns400() throws Exception {
        mockMvc.perform(get("/accounts/1/transactions?from=abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getHistory_whenUnexpectedError_returns500() throws Exception {
        when(transactionHistoryService.getHistory(eq(1L), any(), anyInt(), anyInt()))
                .thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/accounts/1/transactions"))
                .andExpect(status().isInternalServerError());
    }
}