package com.minibank.minibank.unit.service;

import com.minibank.minibank.dto.TransactionResponse;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.entity.Transaction;
import com.minibank.minibank.entity.TransactionStatus;
import com.minibank.minibank.entity.TransactionType;
import com.minibank.minibank.exception.AccountNotActiveException;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.InsufficientFundsException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.TransactionRepository;
import com.minibank.minibank.service.TransactionService;
import com.minibank.minibank.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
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
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    private Account account;

    @BeforeEach
    void setUp() {
        account = TestDataFactory.createAccount(1L, "1111111111", AccountType.CHECKING);
        account.setBalance(new BigDecimal("100.00"));
        lenient().when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
        lenient().when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void deposit_whenValidRequest_increasesBalanceAndSavesDepositTransaction() {
        // when
        TransactionResponse response = transactionService.deposit(1L, new BigDecimal("50.00"));

        // then
        assertEquals(new BigDecimal("150.00"), account.getBalance());
        assertEquals(new BigDecimal("150.00"), response.balanceAfter());
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction saved = transactionCaptor.getValue();
        assertEquals(TransactionType.DEPOSIT, saved.getType());
        assertEquals(TransactionStatus.SUCCESSFUL, saved.getStatus());
        assertEquals(new BigDecimal("50.00"), saved.getAmount());
        assertSame(account, saved.getToAccount());
        assertNull(saved.getFromAccount());
    }

    @Test
    void deposit_whenAccountNotFound_throwsAccountNotFoundExceptionWithStatus404() {
        // given
        when(accountRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        // when
        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> transactionService.deposit(999L, new BigDecimal("10.00")));

        // then
        assertEquals(404, exception.getErrorResponse().status());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void deposit_whenAccountStatusIsFrozen_throwsAccountNotActiveExceptionWithStatus409() {
        // given
        account.setStatus(AccountStatus.FROZEN);

        // when
        AccountNotActiveException exception = assertThrows(AccountNotActiveException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));

        // then
        assertEquals(409, exception.getErrorResponse().status());
        assertEquals(new BigDecimal("100.00"), account.getBalance());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void deposit_whenFrozenFlagIsSet_throwsAccountNotActiveException() {
        // given
        account.setFrozen(true);

        // when and then
        assertThrows(AccountNotActiveException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));
    }

    @Test
    void deposit_whenDatabaseFails_throwsAccountServiceExceptionWithStatus500() {
        // given
        doThrow(new DataAccessResourceFailureException("db down"))
                .when(transactionRepository).save(any(Transaction.class));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Could not deposit to account 1", exception.getMessage());
        assertEquals(500, exception.getErrorResponse().status());
    }

    @Test
    void withdraw_whenEnoughMoney_decreasesBalanceAndSavesWithdrawalTransaction() {
        // when
        TransactionResponse response = transactionService.withdraw(1L, new BigDecimal("30.00"));

        // then
        assertEquals(new BigDecimal("70.00"), account.getBalance());
        assertEquals(new BigDecimal("70.00"), response.balanceAfter());
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction saved = transactionCaptor.getValue();
        assertEquals(TransactionType.WITHDRAWAL, saved.getType());
        assertEquals(TransactionStatus.SUCCESSFUL, saved.getStatus());
        assertSame(account, saved.getFromAccount());
        assertNull(saved.getToAccount());
    }

    @Test
    void withdraw_whenAmountEqualsBalance_leavesZeroBalance() {
        // when
        transactionService.withdraw(1L, new BigDecimal("100.00"));

        // then
        assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
    }

    @Test
    void withdraw_whenNotEnoughMoney_throwsInsufficientFundsExceptionAndKeepsBalance() {
        // when
        InsufficientFundsException exception = assertThrows(InsufficientFundsException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("100.01")));

        // then
        assertEquals(409, exception.getErrorResponse().status());
        assertEquals(new BigDecimal("100.00"), account.getBalance());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void withdraw_whenAccountNotFound_throwsAccountNotFoundException() {
        // given
        when(accountRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        // when and then
        assertThrows(AccountNotFoundException.class,
                () -> transactionService.withdraw(999L, new BigDecimal("10.00")));
    }

    @Test
    void withdraw_whenAccountIsNotActive_throwsAccountNotActiveException() {
        // given
        account.setStatus(AccountStatus.CLOSED);

        // when and then
        assertThrows(AccountNotActiveException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("10.00")));
    }

    @Test
    void deposit_whenUnexpectedError_throwsAccountServiceException() {
        // given
        doThrow(new IllegalStateException("boom"))
                .when(transactionRepository).save(any(Transaction.class));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Unexpected error while depositing to account 1", exception.getMessage());
    }

    @Test
    void withdraw_whenDatabaseFails_throwsAccountServiceException() {
        // given
        doThrow(new DataAccessResourceFailureException("db down"))
                .when(transactionRepository).save(any(Transaction.class));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Could not withdraw from account 1", exception.getMessage());
    }

    @Test
    void withdraw_whenUnexpectedError_throwsAccountServiceException() {
        // given
        doThrow(new IllegalStateException("boom"))
                .when(transactionRepository).save(any(Transaction.class));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.withdraw(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Unexpected error while withdrawing from account 1", exception.getMessage());
    }

    @Test
    void deposit_whenDatabaseFailsOnAccountLookup_throwsAccountServiceException() {
        // given
        when(accountRepository.findByIdForUpdate(1L))
                .thenThrow(new DataAccessResourceFailureException("db down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Could not get account with id 1", exception.getMessage());
    }

    @Test
    void deposit_whenUnexpectedErrorOnAccountLookup_throwsAccountServiceException() {
        // given
        when(accountRepository.findByIdForUpdate(1L)).thenThrow(new IllegalStateException("boom"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> transactionService.deposit(1L, new BigDecimal("10.00")));

        // then
        assertEquals("Unexpected error while getting account with id 1", exception.getMessage());
    }
}