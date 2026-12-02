package com.minibank.minibank.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.AccountResponse;
import com.minibank.minibank.dto.CreateAccountRequest;
import com.minibank.minibank.entity.Account;
import com.minibank.minibank.entity.AccountStatus;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.AccountNotFoundException;
import com.minibank.minibank.exception.AccountServiceException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.repository.AccountRepository;
import com.minibank.minibank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for working with bank accounts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new account for an existing user with a unique account number, zero balance and ACTIVE status.
     *
     * @param request the request containing the owner id and the account type
     * @return the created account
     * @throws UserNotFoundException   if the owner does not exist
     * @throws AccountServiceException if the account cannot be created
     */
    public AccountResponse createAccount(CreateAccountRequest request)
            throws UserNotFoundException, AccountServiceException {
        log.info("Creating account of type {} for user {}", request.type(), request.userId());
        User owner = findOwner(request.userId());
        try {
            Account account = new Account();
            account.setAccountNumber(generateAccountNumber());
            account.setBalance(BigDecimal.ZERO);
            account.setType(request.type());
            account.setStatus(AccountStatus.ACTIVE);
            account.setOwner(owner);
            Account savedAccount = accountRepository.save(account);
            log.info("Account {} created with type {}", savedAccount.getAccountNumber(), savedAccount.getType());
            return AccountResponse.from(savedAccount);
        } catch (AccountServiceException e) {
            // already our own exception (from generateAccountNumber), pass it on unchanged
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while creating account of type {}", request.type(), e);
            throw new AccountServiceException("Could not create account", e);
        } catch (Exception e) {
            log.error("Unexpected error while creating account of type {}", request.type(), e);
            throw new AccountServiceException("Unexpected error while creating account", e);
        }
    }

    /**
     * Finds an account by its id.
     *
     * @param id the id of the account
     * @return the found account
     * @throws AccountNotFoundException if no account with this id exists
     * @throws AccountServiceException  if the account cannot be read
     */
    public AccountResponse getAccount(Long id) throws AccountNotFoundException, AccountServiceException {
        log.info("Getting account with id {}", id);
        Optional<Account> account;
        try {
            account = accountRepository.findById(id);
        } catch (DataAccessException e) {
            log.error("Database error while getting account with id {}", id, e);
            throw new AccountServiceException("Could not get account with id " + id, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting account with id {}", id, e);
            throw new AccountServiceException("Unexpected error while getting account with id " + id, e);
        }
        if (account.isEmpty()) {
            log.warn("Account with id {} not found", id);
            throw new AccountNotFoundException(id);
        }
        return AccountResponse.from(account.get());
    }

    /**
     * Returns all accounts.
     *
     * @return the list of all accounts
     * @throws AccountServiceException if the accounts cannot be read
     */
    public List<AccountResponse> listAccounts() throws AccountServiceException {
        log.info("Listing all accounts");
        try {
            return accountRepository.findAll().stream()
                    .map(AccountResponse::from)
                    .toList();
        } catch (DataAccessException e) {
            log.error("Database error while listing accounts", e);
            throw new AccountServiceException("Could not list accounts", e);
        } catch (Exception e) {
            log.error("Unexpected error while listing accounts", e);
            throw new AccountServiceException("Unexpected error while listing accounts", e);
        }
    }

    /**
     * Finds the user who will own the new account.
     *
     * @param userId the id of the user
     * @return the found user
     * @throws UserNotFoundException   if no user with this id exists
     * @throws AccountServiceException if the user cannot be read
     */
    private User findOwner(Long userId) throws UserNotFoundException, AccountServiceException {
        log.info("Looking for owner with id {}", userId);
        Optional<User> owner;
        try {
            owner = userRepository.findById(userId);
        } catch (DataAccessException e) {
            log.error("Database error while getting user with id {}", userId, e);
            throw new AccountServiceException("Could not get user with id " + userId, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting user with id {}", userId, e);
            throw new AccountServiceException("Unexpected error while getting user with id " + userId, e);
        }
        if (owner.isEmpty()) {
            log.warn("User with id {} not found", userId);
            throw new UserNotFoundException(userId);
        }
        return owner.get();
    }

    /**
     * Generates the next account number: the biggest existing number plus 1.
     * If there are no accounts yet, the first number from {@link Constants#FIRST_ACCOUNT_NUMBER} is used.
     *
     * @return the new account number
     * @throws AccountServiceException if the number cannot be generated
     */
    private String generateAccountNumber() {
        log.info("Generating a new account number");
        try {
            long nextNumber = accountRepository.findTopByOrderByAccountNumberDesc()
                    .map(account -> Long.parseLong(account.getAccountNumber()) + 1)
                    .orElse(Constants.FIRST_ACCOUNT_NUMBER);
            return String.valueOf(nextNumber);
        } catch (DataAccessException e) {
            log.error("Database error while generating account number", e);
            throw new AccountServiceException("Could not generate account number", e);
        } catch (Exception e) {
            log.error("Unexpected error while generating account number", e);
            throw new AccountServiceException("Unexpected error while generating account number", e);
        }
    }
}