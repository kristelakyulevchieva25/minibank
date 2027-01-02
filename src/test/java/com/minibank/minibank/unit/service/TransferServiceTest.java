package com.minibank.minibank.unit.service;

import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.entity.Transaction;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotActiveException;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.exception.SameAccountException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import com.minibank.minibank.service.TransactionService;
import com.minibank.minibank.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    private Account first;
    private Account second;

    @BeforeEach
    void setUp() {
        first = TestDataFactory.createAccount(1L, "1111111111", AccountType.CHECKING);
        first.setBalance(new BigDecimal("100.00"));
        second = TestDataFactory.createAccount(2L, "2222222222", AccountType.SAVINGS);
        second.setBalance(new BigDecimal("20.00"));
        lenient().when(accountRepository.findIdByAccountNumber("1111111111")).thenReturn(Optional.of(1L));
        lenient().when(accountRepository.findIdByAccountNumber("2222222222")).thenReturn(Optional.of(2L));
        lenient().when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(first));
        lenient().when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(second));
        lenient().when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void transfer_whenValidRequest_movesMoneyAndSavesTransferTransaction() {
        TransactionResponse response = transactionService.transfer(1L, "2222222222", new BigDecimal("30.00"));

        assertEquals(new BigDecimal("70.00"), first.getBalance());
        assertEquals(new BigDecimal("50.00"), second.getBalance());
        assertEquals(new BigDecimal("70.00"), response.balanceAfter());
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction saved = transactionCaptor.getValue();
        assertEquals(TransactionType.TRANSFER, saved.getType());
        assertSame(first, saved.getFromAccount());
        assertSame(second, saved.getToAccount());
    }

    @Test
    void transfer_whenSenderHasBiggerId_stillLocksSmallerIdFirst() {
        transactionService.transfer(2L, "1111111111", new BigDecimal("5.00"));

        InOrder order = inOrder(accountRepository);
        order.verify(accountRepository).findByIdForUpdate(1L);
        order.verify(accountRepository).findByIdForUpdate(2L);
        assertEquals(new BigDecimal("15.00"), second.getBalance());
        assertEquals(new BigDecimal("105.00"), first.getBalance());
    }

    @Test
    void transfer_whenSameAccount_throwsSameAccountExceptionWithStatus400() {
        SameAccountException exception = assertThrows(SameAccountException.class,
                () -> transactionService.transfer(1L, "1111111111", BigDecimal.ONE));

        assertEquals(400, exception.getErrorResponse().status());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_whenTargetDoesNotExist_throwsAccountNotFoundException() {
        when(accountRepository.findIdByAccountNumber("999")).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> transactionService.transfer(1L, "999", BigDecimal.ONE));

        assertEquals("Account with number 999 not found", exception.getMessage());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_whenNotEnoughMoney_keepsBothBalances() {
        assertThrows(InsufficientFundsException.class,
                () -> transactionService.transfer(1L, "2222222222", new BigDecimal("100.01")));

        assertEquals(new BigDecimal("100.00"), first.getBalance());
        assertEquals(new BigDecimal("20.00"), second.getBalance());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_whenTargetIsFrozen_throwsAccountNotActiveException() {
        second.setFrozen(true);

        assertThrows(AccountNotActiveException.class,
                () -> transactionService.transfer(1L, "2222222222", BigDecimal.ONE));

        assertEquals(new BigDecimal("100.00"), first.getBalance());
    }

    @Test
    void transfer_whenDatabaseFailsOnSave_throwsAccountServiceException() {
        doThrow(new DataAccessResourceFailureException("db down"))
                .when(transactionRepository).save(any(Transaction.class));

        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.transfer(1L, "2222222222", BigDecimal.ONE));

        assertEquals("Could not transfer from account 1", exception.getMessage());
    }

    @Test
    void transfer_whenUnexpectedErrorOnSave_throwsAccountServiceException() {
        doThrow(new IllegalStateException("boom"))
                .when(transactionRepository).save(any(Transaction.class));

        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.transfer(1L, "2222222222", BigDecimal.ONE));

        assertEquals("Unexpected error while transferring from account 1", exception.getMessage());
    }

    @Test
    void transfer_whenDatabaseFailsOnLookup_throwsAccountServiceException() {
        when(accountRepository.findIdByAccountNumber("2222222222"))
                .thenThrow(new DataAccessResourceFailureException("db down"));

        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.transfer(1L, "2222222222", BigDecimal.ONE));

        assertEquals("Could not get account with number 2222222222", exception.getMessage());
    }

    @Test
    void transfer_whenUnexpectedErrorOnLookup_throwsAccountServiceException() {
        when(accountRepository.findIdByAccountNumber("2222222222")).thenThrow(new IllegalStateException("boom"));

        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.transfer(1L, "2222222222", BigDecimal.ONE));

        assertEquals("Unexpected error while getting account with number 2222222222", exception.getMessage());
    }
}