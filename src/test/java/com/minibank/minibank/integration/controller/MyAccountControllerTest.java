package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.MyAccountController;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.service.AccountService;
import com.minibank.minibank.service.MyAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MyAccountController.class)
class MyAccountControllerTest {

    private static final AccountResponse ACCOUNT = new AccountResponse(
            1L, "1000000000", BigDecimal.ZERO, AccountType.SAVINGS, AccountStatus.ACTIVE);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MyAccountService myAccountService;

    @MockitoBean
    private AccountService accountService;

    @Test
    void listMyAccounts_returns200() throws Exception {
        when(myAccountService.listAccounts(1L)).thenReturn(List.of(ACCOUNT));

        mockMvc.perform(get("/me/accounts").principal(() -> "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountNumber").value("1000000000"));
    }

    @Test
    void listMyAccounts_whenServiceFails_returns500() throws Exception {
        when(myAccountService.listAccounts(1L))
                .thenThrow(new AccountServiceException("Could not list accounts", new RuntimeException()));

        mockMvc.perform(get("/me/accounts").principal(() -> "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void createMyAccount_returns201() throws Exception {
        when(accountService.createAccount(any())).thenReturn(ACCOUNT);

        mockMvc.perform(post("/me/accounts").principal(() -> "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"SAVINGS\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void createMyAccount_whenTypeIsMissing_returns400() throws Exception {
        mockMvc.perform(post("/me/accounts").principal(() -> "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}