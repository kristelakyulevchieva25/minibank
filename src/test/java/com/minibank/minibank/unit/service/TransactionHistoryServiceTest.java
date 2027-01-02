package com.minibank.minibank.unit.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.TransactionHistoryFilter;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import com.minibank.minibank.service.TransactionHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceTest {

    private static final TransactionHistoryFilter NO_FILTER =
            new TransactionHistoryFilter(null, null, null, null, null);

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionHistoryService service;

    private Instant oneYearAgo() {
        ZoneId zone = ZoneId.of(Constants.BANK_TIME_ZONE);
        return LocalDate.now(zone).minusYears(1).atStartOfDay(zone).toInstant();
    }

    private void accountExistsWithEmptyHistory() {
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(transactionRepository.findHistory(anyLong(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Page.empty());
    }

    @Test
    void getHistory_withoutFilters_usesDefaults() throws Exception {
        accountExistsWithEmptyHistory();

        service.getHistory(1L, NO_FILTER, 0, 10);

        verify(transactionRepository).findHistory(eq(1L), eq(oneYearAgo()), any(), any(),
                eq(Constants.MAX_AMOUNT), eq(List.of(TransactionType.values())), eq(PageRequest.of(0, 10)));
    }

    @Test
    void getHistory_whenFromIsOlderThanOneYear_startsOneYearAgo() throws Exception {
        accountExistsWithEmptyHistory();
        TransactionHistoryFilter filter =
                new TransactionHistoryFilter(LocalDate.of(2000, 1, 1), null, null, null, null);

        service.getHistory(1L, filter, 0, 10);

        verify(transactionRepository).findHistory(eq(1L), eq(oneYearAgo()), any(), any(), any(), any(), any());
    }

    @Test
    void getHistory_whenPageAndSizeAreOutOfRange_usesAllowedValues() throws Exception {
        accountExistsWithEmptyHistory();

        service.getHistory(1L, NO_FILTER, -1, 1000);

        verify(transactionRepository).findHistory(eq(1L), any(), any(), any(), any(), any(),
                eq(PageRequest.of(0, Constants.MAX_PAGE_SIZE)));
    }

    @Test
    void getHistory_withType_searchesOnlyThatType() throws Exception {
        accountExistsWithEmptyHistory();
        TransactionHistoryFilter filter =
                new TransactionHistoryFilter(null, null, null, null, TransactionType.DEPOSIT);

        service.getHistory(1L, filter, 0, 10);

        verify(transactionRepository).findHistory(eq(1L), any(), any(), any(), any(),
                eq(List.of(TransactionType.DEPOSIT)), any());
    }

    @Test
    void getHistory_whenAccountIsMissing_throwsNotFound() {
        when(accountRepository.existsById(1L)).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () -> service.getHistory(1L, NO_FILTER, 0, 10));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getHistory_whenAccountCheckHasDatabaseError_throwsServiceException() {
        when(accountRepository.existsById(1L)).thenThrow(new DataAccessResourceFailureException("down"));

        assertThrows(AccountServiceException.class, () -> service.getHistory(1L, NO_FILTER, 0, 10));
    }

    @Test
    void getHistory_whenAccountCheckFails_throwsServiceException() {
        when(accountRepository.existsById(1L)).thenThrow(new IllegalStateException("boom"));

        assertThrows(AccountServiceException.class, () -> service.getHistory(1L, NO_FILTER, 0, 10));
    }

    @Test
    void getHistory_whenQueryHasDatabaseError_throwsServiceException() {
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(transactionRepository.findHistory(anyLong(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new DataAccessResourceFailureException("down"));

        assertThrows(AccountServiceException.class, () -> service.getHistory(1L, NO_FILTER, 0, 10));
    }

    @Test
    void getHistory_whenQueryFails_throwsServiceException() {
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(transactionRepository.findHistory(anyLong(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("boom"));

        assertThrows(AccountServiceException.class, () -> service.getHistory(1L, NO_FILTER, 0, 10));
    }
}