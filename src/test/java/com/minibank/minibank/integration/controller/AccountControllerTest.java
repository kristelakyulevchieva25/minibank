package com.minibank.minibank.integration.controller;

import com.minibank.minibank.constant.ApiStatus;
import com.minibank.minibank.controller.AccountController;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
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

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void createAccount_whenValidRequest_returns201() throws Exception {
        // given
        when(accountService.createAccount(any())).thenReturn(
                new AccountResponse(1L, "1234567890", BigDecimal.ZERO,
                        AccountType.SAVINGS, AccountStatus.ACTIVE));

        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"type\":\"SAVINGS\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createAccount_whenTypeIsMissing_returns400WithErrorResponse() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.error").value("type: must not be null"));
    }

    @Test
    void createAccount_whenUserIdIsMissing_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"SAVINGS\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_whenUserNotFound_returns404WithMessage() throws Exception {
        // given
        when(accountService.createAccount(any())).thenThrow(new UserNotFoundException(5L));

        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"type\":\"SAVINGS\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with id 5 not found"));
    }

    @Test
    void createAccount_whenServiceThrowsAccountServiceException_returnsStatusFromException() throws Exception {
        // given
        when(accountService.createAccount(any()))
                .thenThrow(new AccountServiceException(ApiStatus.CONFLICT, "Account already exists", null));

        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"type\":\"SAVINGS\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Account already exists"));
    }

    @Test
    void createAccount_whenServiceFails_returns500WithGeneralMessage() throws Exception {
        // given
        when(accountService.createAccount(any()))
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when and then
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"type\":\"SAVINGS\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while creating the account"));
    }

    @Test
    void getAccount_whenExists_returns200WithAccount() throws Exception {
        // given
        when(accountService.getAccount(1L)).thenReturn(
                new AccountResponse(1L, "1234567890", BigDecimal.ZERO,
                        AccountType.CHECKING, AccountStatus.ACTIVE));

        // when and then
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.type").value("CHECKING"));
    }

    @Test
    void getAccount_whenNotFound_returns404WithMessage() throws Exception {
        // given
        when(accountService.getAccount(999L)).thenThrow(new AccountNotFoundException(999L));

        // when and then
        mockMvc.perform(get("/accounts/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Account with id 999 not found"));
    }

    @Test
    void getAccount_whenServiceFails_returns500WithGeneralMessage() throws Exception {
        // given
        when(accountService.getAccount(1L))
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when and then
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while getting the account"));
    }

    @Test
    void listAccounts_whenAccountsExist_returns200WithList() throws Exception {
        // given
        when(accountService.listAccounts()).thenReturn(List.of(
                new AccountResponse(1L, "1111111111", BigDecimal.ZERO, AccountType.SAVINGS, AccountStatus.ACTIVE),
                new AccountResponse(2L, "2222222222", BigDecimal.ZERO, AccountType.CHECKING, AccountStatus.ACTIVE)));

        // when and then
        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].accountNumber").value("1111111111"));
    }

    @Test
    void listAccounts_whenServiceFails_returns500WithGeneralMessage() throws Exception {
        // given
        when(accountService.listAccounts())
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when and then
        mockMvc.perform(get("/accounts"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while listing the accounts"));
    }
}