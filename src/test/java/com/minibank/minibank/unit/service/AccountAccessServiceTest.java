package com.minibank.minibank.unit.service;

import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.service.AccountAccessService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountAccessServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountAccessService service;

    @Test
    void canUse_whenUserIsOwner_returnsTrue() {
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(accountRepository.existsByIdAndOwnerId(1L, 2L)).thenReturn(true);

        assertTrue(service.canUse("1", "2"));
    }

    @Test
    void canUse_whenUserIsNotOwner_returnsFalse() {
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(accountRepository.existsByIdAndOwnerId(1L, 2L)).thenReturn(false);

        assertFalse(service.canUse("1", "2"));
    }

    @Test
    void canUse_whenAccountIsMissing_returnsTrue() {
        when(accountRepository.existsById(1L)).thenReturn(false);

        assertTrue(service.canUse("1", "2"));
    }

    @Test
    void canUse_withoutLogin_returnsFalse() {
        assertFalse(service.canUse("1", "anonymousUser"));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void canUse_whenDatabaseFails_returnsFalse() {
        when(accountRepository.existsById(1L)).thenThrow(new DataAccessResourceFailureException("down"));

        assertFalse(service.canUse("1", "2"));
    }
}