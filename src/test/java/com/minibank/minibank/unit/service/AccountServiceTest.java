package com.minibank.minibank.unit.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.AccountType;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.UserRepository;
import com.minibank.minibank.service.AccountService;
import com.minibank.minibank.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    @Captor
    private ArgumentCaptor<Account> accountCaptor;

    private Account firstAccount;
    private Account secondAccount;
    private User owner;

    @BeforeEach
    void setUp() {
        firstAccount = TestDataFactory.createAccount(1L, "1111111111", AccountType.SAVINGS);
        secondAccount = TestDataFactory.createAccount(2L, "2222222222", AccountType.CHECKING);
        owner = new User();
        owner.setId(1L);
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
    }

    @Test
    void createAccount_whenValidRequest_returnsActiveAccountWithZeroBalance() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        AccountResponse response = accountService.createAccount(request);

        // then
        verify(accountRepository).save(accountCaptor.capture());
        Account savedAccount = accountCaptor.getValue();
        assertEquals(AccountStatus.ACTIVE, savedAccount.getStatus());
        assertEquals(AccountType.SAVINGS, savedAccount.getType());
        assertEquals(BigDecimal.ZERO, response.balance());
        assertEquals(AccountType.SAVINGS, response.type());
        assertEquals(AccountStatus.ACTIVE, response.status());
        assertEquals(10, response.accountNumber().length());
    }

    @Test
    void createAccount_whenValidRequest_setsOwnerOnAccount() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        accountService.createAccount(request);

        // then
        verify(accountRepository).save(accountCaptor.capture());
        assertSame(owner, accountCaptor.getValue().getOwner());
    }

    @Test
    void createAccount_whenUserNotFound_throwsUserNotFoundExceptionWithStatus404() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(999L, AccountType.SAVINGS);
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // when
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> accountService.createAccount(request));

        // then
        assertEquals("User with id 999 not found", exception.getMessage());
        assertEquals(404, exception.getErrorResponse().status());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_whenUserLookupFails_throwsAccountServiceException() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(userRepository.findById(1L))
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.createAccount(request));

        // then
        assertEquals("Could not get user with id 1", exception.getMessage());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_whenNoAccountsExist_usesFirstAccountNumber() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(accountRepository.findTopByOrderByAccountNumberDesc()).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        AccountResponse response = accountService.createAccount(request);

        // then
        assertEquals(String.valueOf(Constants.FIRST_ACCOUNT_NUMBER), response.accountNumber());
    }

    @Test
    void createAccount_whenAccountsExist_usesBiggestNumberPlusOne() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.CHECKING);
        when(accountRepository.findTopByOrderByAccountNumberDesc()).thenReturn(Optional.of(secondAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        AccountResponse response = accountService.createAccount(request);

        // then
        assertEquals("2222222223", response.accountNumber());
    }

    @Test
    void createAccount_whenGeneratingNumberFails_throwsAccountServiceException() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(accountRepository.findTopByOrderByAccountNumberDesc())
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.createAccount(request));

        // then
        assertEquals("Could not generate account number", exception.getMessage());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_whenDatabaseFails_throwsAccountServiceException() {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, AccountType.SAVINGS);
        when(accountRepository.save(any(Account.class)))
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.createAccount(request));

        // then
        assertEquals("Could not create account", exception.getMessage());
        assertEquals(500, exception.getErrorResponse().status());
        assertInstanceOf(DataAccessResourceFailureException.class, exception.getCause());
    }

    @ParameterizedTest
    @EnumSource(AccountType.class)
    void createAccount_forEveryAccountType_createsActiveAccount(AccountType type) {
        // given
        CreateAccountRequest request = new CreateAccountRequest(1L, type);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        AccountResponse response = accountService.createAccount(request);

        // then
        assertEquals(type, response.type());
        assertEquals(AccountStatus.ACTIVE, response.status());
    }

    @Test
    void getAccount_whenExists_returnsAccount() {
        // given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(firstAccount));

        // when
        AccountResponse response = accountService.getAccount(1L);

        // then
        verify(accountRepository).findById(1L);
        assertEquals(1L, response.id());
        assertEquals("1111111111", response.accountNumber());
        assertEquals(AccountType.SAVINGS, response.type());
    }

    @Test
    void getAccount_whenNotFound_throwsNotFoundExceptionWithStatus404() {
        // given
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        // when
        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccount(999L));

        // then
        assertEquals("Account with id 999 not found", exception.getMessage());
        assertEquals(404, exception.getErrorResponse().status());
    }

    @Test
    void getAccount_whenDatabaseFails_throwsAccountServiceException() {
        // given
        when(accountRepository.findById(1L))
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.getAccount(1L));

        // then
        assertEquals("Could not get account with id 1", exception.getMessage());
    }

    @Test
    void listAccounts_whenAccountsExist_returnsAllAccounts() {
        // given
        when(accountRepository.findAll()).thenReturn(List.of(firstAccount, secondAccount));

        // when
        List<AccountResponse> result = accountService.listAccounts();

        // then
        verify(accountRepository).findAll();
        assertEquals(2, result.size());
        assertEquals("1111111111", result.get(0).accountNumber());
        assertEquals("2222222222", result.get(1).accountNumber());
    }

    @Test
    void listAccounts_whenNoAccounts_returnsEmptyList() {
        // given
        when(accountRepository.findAll()).thenReturn(List.of());

        // when
        List<AccountResponse> result = accountService.listAccounts();

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void listAccounts_whenDatabaseFails_throwsAccountServiceException() {
        // given
        when(accountRepository.findAll())
                .thenThrow(new DataAccessResourceFailureException("Database is down"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.listAccounts());

        // then
        assertEquals("Could not list accounts", exception.getMessage());
    }

    @Test
    void listAccounts_whenUnexpectedErrorHappens_throwsAccountServiceException() {
        // given
        when(accountRepository.findAll()).thenThrow(new IllegalStateException("Something unexpected"));

        // when
        AccountServiceException exception = assertThrows(AccountServiceException.class,
                () -> accountService.listAccounts());

        // then
        assertEquals("Unexpected error while listing accounts", exception.getMessage());
    }
}