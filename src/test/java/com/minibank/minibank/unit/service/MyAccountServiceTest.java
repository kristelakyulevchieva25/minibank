package com.minibank.minibank.unit.service;

import com.minibank.minibank.entity.Account;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.service.MyAccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MyAccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private MyAccountService service;

    @Test
    void listAccounts_returnsAccountsOfTheUser() throws Exception {
        when(accountRepository.findByOwnerIdOrderById(1L)).thenReturn(List.of(new Account(), new Account()));

        assertEquals(2, service.listAccounts(1L).size());
    }

    @Test
    void listAccounts_whenDatabaseFails_throwsServiceException() {
        when(accountRepository.findByOwnerIdOrderById(1L))
                .thenThrow(new DataAccessResourceFailureException("down"));

        assertThrows(AccountServiceException.class, () -> service.listAccounts(1L));
    }

    @Test
    void listAccounts_whenUnexpectedErrorHappens_throwsServiceException() {
        when(accountRepository.findByOwnerIdOrderById(1L)).thenThrow(new IllegalStateException("boom"));

        assertThrows(AccountServiceException.class, () -> service.listAccounts(1L));
    }
}